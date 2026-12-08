import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

class CarregarPosicaoEstoque {
    private record Extracao(String fonte, String categoria, List<String> arquivos) {}

    private static final Extracao UFX_INTERNO =
        new Extracao("UFX", "INTERNO", List.of("ufx_estoque_interno_carga.sql"));
    private static final Extracao UFX_SEGREGADO =
        new Extracao("UFX", "SEGREGADO", List.of("ufx_estoque_segregado_carga.sql"));
    private static final Extracao UFX_VP =
        new Extracao("UFX", "VP", List.of("ufx_estoque_vp_carga_1.sql", "ufx_estoque_vp_carga_2.sql"));
    private static final Extracao S00_SEGREGADO =
        new Extracao("S00", "SEGREGADO", List.of(
            "s00_estoque_segregado_carga_1.sql", "s00_estoque_segregado_carga_2.sql",
            "s00_estoque_segregado_carga_3.sql", "s00_estoque_segregado_carga_4.sql"));
    private static final Extracao S00_INTERNO =
        new Extracao("S00", "INTERNO", List.of("s00_estoque_proprio_carga.sql"));
    private static final Extracao IND_INTERNO =
        new Extracao("IND", "INTERNO", List.of("ind_estoque_interno_carga.sql"));
    private static final Extracao S00_ARMAZENADO = new Extracao("S00", "ARMAZENADO", List.of(
        "s00_estoque_armazenado_carga_01.sql", "s00_estoque_armazenado_carga_21.sql",
        "s00_estoque_armazenado_carga_41.sql", "s00_estoque_armazenado_carga_61.sql"));

    private static final String POSICOES = """
        CREATE TEMP TABLE saldos ON COMMIT DROP AS
        SELECT empresa, produto, lote_interno, lote_fabricante, validade,
               local_segregado, cod_ibge, numero_vale,
               sum(quantidade) AS quantidade
        FROM saldos_extraidos
        GROUP BY empresa, produto, lote_interno, lote_fabricante, validade, local_segregado, cod_ibge, numero_vale
        HAVING sum(quantidade) <> 0
        """;

    private static final String LOTES = """
        INSERT INTO novo_estoque_lote (
            carga_id, fonte, codigo_empresa, codigo_produto, codigo_interno, codigo_fabricante, validade
        )
        SELECT ?, ?, l.empresa, l.produto, l.lote_interno, l.lote_fabricante, l.validade
        FROM (
            SELECT DISTINCT empresa, produto, lote_interno, lote_fabricante, validade
            FROM saldos
            WHERE lote_interno IS NOT NULL OR lote_fabricante IS NOT NULL OR validade IS NOT NULL
        ) l
        """;

    private static final String PUBLICAR_POSICOES = """
        INSERT INTO novo_estoque_posicao (
            carga_id, fonte, codigo_empresa, codigo_produto, cod_ibge, lote_id,
            codigo_local_segregado, numero_vale, quantidade
        )
        SELECT c.id, c.fonte, s.empresa, s.produto, coalesce(s.cod_ibge, local.cod_ibge), l.id,
               s.local_segregado, s.numero_vale, s.quantidade
        FROM saldos s
        JOIN novo_estoque_carga c ON c.id = ?
        LEFT JOIN novo_estoque_empresa_origem e ON e.fonte = c.fonte AND e.codigo_empresa = s.empresa
        LEFT JOIN novo_estoque_empresa local ON local.cnpj =
            CASE WHEN c.categoria = 'ARMAZENADO' THEN e.cnpj_unidade
                 WHEN c.categoria = 'INTERNO' THEN e.cnpj_titular END
        LEFT JOIN novo_estoque_lote l ON l.carga_id = c.id
            AND l.codigo_empresa = s.empresa AND l.codigo_produto = s.produto
            AND l.codigo_interno IS NOT DISTINCT FROM s.lote_interno
            AND l.codigo_fabricante IS NOT DISTINCT FROM s.lote_fabricante
            AND l.validade IS NOT DISTINCT FROM s.validade
        """;

    public static void main(String[] args) throws Exception {
        var restaurar = args.length == 3 && args[1].equals("restaurar");
        if (args.length != 1 && !restaurar) {
            throw new IllegalArgumentException(
                "Use UFX_INTERNO, UFX_SEGREGADO, UFX_VP, S00_INTERNO, S00_SEGREGADO, S00_ARMAZENADO ou IND_INTERNO"
                    + ", com restaurar <id> opcional.");
        }
        var extracao = switch (args[0]) {
            case "UFX_INTERNO" -> UFX_INTERNO;
            case "UFX_SEGREGADO" -> UFX_SEGREGADO;
            case "UFX_VP" -> UFX_VP;
            case "S00_SEGREGADO" -> S00_SEGREGADO;
            case "S00_INTERNO" -> S00_INTERNO;
            case "S00_ARMAZENADO" -> S00_ARMAZENADO;
            case "IND_INTERNO" -> IND_INTERNO;
            default -> throw new IllegalArgumentException("Extração desconhecida: " + args[0]);
        };
        var carga = restaurar ? UUID.fromString(args[2]) : UUID.randomUUID();
        try (var tentativa = TentativaCarga.iniciar(conectar("PRODUTOS_DESTINO"), "ESTOQUE_" + args[0], extracao.fonte(), extracao.categoria());
             var destino = conectar("PRODUTOS_DESTINO")) {
            destino.setAutoCommit(false);
            try {
                try (var comando = destino.prepareStatement("SELECT pg_advisory_xact_lock(hashtext(?))")) {
                    comando.setString(1, "novo_estoque:" + extracao.fonte() + ":" + extracao.categoria());
                    comando.execute();
                }
                if (!restaurar) {
                    carregar(destino, carga, extracao);
                    executar(destino, "UPDATE novo_estoque_carga SET concluida_em = clock_timestamp() WHERE id = ?", carga);
                }
                executar(destino, """
                    UPDATE novo_estoque_carga SET publicada = false
                    WHERE fonte = ? AND categoria = ? AND publicada
                    """, extracao.fonte(), extracao.categoria());
                if (executar(destino, """
                    UPDATE novo_estoque_carga SET publicada = true
                    WHERE id = ? AND fonte = ? AND categoria = ?
                    """, carga, extracao.fonte(), extracao.categoria()) != 1) {
                    throw new SQLException("Carga inexistente para a fonte e categoria: " + carga);
                }
                tentativa.publicar(destino, "novo_estoque_carga", carga);
                destino.commit();
                tentativa.confirmar();
                System.out.printf("Carga %s %s publicada: %s%n", extracao.fonte(), extracao.categoria(), carga);
            } catch (Exception falha) {
                destino.rollback();
                tentativa.falhar(falha);
                throw falha;
            }
        }
    }

    private static void carregar(Connection destino, UUID carga, Extracao extracao) throws Exception {
        executar(destino, """
            CREATE TEMP TABLE saldos_extraidos (
                empresa text NOT NULL, produto text NOT NULL CHECK (btrim(produto) <> ''),
                lote_interno text, lote_fabricante text, validade date, local_segregado text,
                cod_ibge text, numero_vale text, quantidade numeric NOT NULL
            ) ON COMMIT DROP
            """);
        long total = 0;
        try (var origem = conectar("PRODUTOS_ORIGEM")) {
            for (var arquivo : extracao.arquivos()) {
                var extraidas = extrair(origem, destino, arquivo, extracao.categoria());
                System.out.printf("%s: %d linhas extraidas.%n", arquivo, extraidas);
                total += extraidas;
            }
        }
        if (total == 0) {
            throw new SQLException("Extracao vazia. A carga anterior foi preservada.");
        }
        executar(destino, POSICOES);
        executar(destino, """
            INSERT INTO novo_estoque_carga (id, fonte, categoria, referencia_em)
            VALUES (?, ?, ?, now())
            """, carga, extracao.fonte(), extracao.categoria());
        var lotes = executar(destino, LOTES, carga, extracao.fonte());
        var posicoes = executar(destino, PUBLICAR_POSICOES, carga);
        System.out.printf("%d linhas extraidas, %d lotes, %d posicoes.%n", total, lotes, posicoes);
    }

    private static long extrair(Connection origem, Connection destino, String arquivo, String categoria) throws Exception {
        var sql = Files.readString(Path.of("database/sql/novo-estoque", arquivo));
        long total = 0;
        try (var consulta = origem.createStatement();
             var linhas = consulta.executeQuery(sql.strip().replaceFirst(";$", ""));
             var gravacao = destino.prepareStatement("INSERT INTO saldos_extraidos VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            while (linhas.next()) {
                gravacao.setString(1, linhas.getString("codigo_empresa").strip());
                gravacao.setString(2, linhas.getString("codigo_produto").strip());
                gravacao.setString(3, limpar(linhas.getString("codigo_lote_interno")));
                gravacao.setString(4, limpar(linhas.getString("codigo_lote_fabricante")));
                gravacao.setObject(5, validade(linhas.getInt("ano_validade"),
                    linhas.getInt("mes_validade"), linhas.getInt("dia_validade")));
                String local = null;
                if (categoria.equals("SEGREGADO")) {
                    var codigoLocal = linhas.getInt("codigo_local_segregado");
                    if (!linhas.wasNull()) {
                        local = Integer.toString(codigoLocal);
                    }
                }
                gravacao.setString(6, local);
                String ibge = null;
                String vale = null;
                if (categoria.equals("VP")) {
                    var codigoIbge = linhas.getInt("codigo_ibge");
                    vale = limpar(linhas.getString("numero_vale"));
                    if (codigoIbge < 1000000 || codigoIbge > 9999999) {
                        throw new SQLException("Município ausente ou inválido no vale " + vale
                            + " da empresa " + linhas.getString("codigo_empresa"));
                    }
                    ibge = Integer.toString(codigoIbge);
                }
                gravacao.setString(7, ibge);
                gravacao.setString(8, vale);
                gravacao.setBigDecimal(9, linhas.getBigDecimal("quantidade"));
                gravacao.addBatch();
                if (++total % 1000 == 0) {
                    gravacao.executeBatch();
                }
            }
            gravacao.executeBatch();
        }
        return total;
    }

    private static LocalDate validade(int ano, int mes, int dia) {
        if (ano < 1000 || ano > 9999) {
            return null;
        }
        try {
            return LocalDate.of(ano, mes, dia);
        } catch (DateTimeException invalida) {
            return null;
        }
    }

    private static String limpar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }

    private static int executar(Connection destino, String sql, Object... parametros) throws SQLException {
        try (var comando = destino.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                comando.setObject(i + 1, parametros[i]);
            }
            return comando.executeUpdate();
        }
    }

    private static Connection conectar(String prefixo) throws SQLException {
        return DriverManager.getConnection(variavel(prefixo + "_URL"),
            variavel(prefixo + "_USUARIO"), variavel(prefixo + "_SENHA"));
    }

    private static String variavel(String nome) {
        var valor = System.getenv(nome);
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Variavel obrigatoria: " + nome);
        }
        return valor;
    }
}

/** A conexão de controle persiste a tentativa mesmo quando a importação sofre rollback. */
final class TentativaCarga implements AutoCloseable {
    private final Connection controle;
    private final UUID id = UUID.randomUUID();
    private final ScheduledExecutorService atividade;
    private boolean concluida;
    private String erro = "Execução encerrada antes da publicação";

    private TentativaCarga(Connection conexao, String rotina, String fonte, String categoria) throws SQLException {
        controle = conexao;
        try {
            controle.setAutoCommit(true);
            try (var stmt = controle.prepareStatement("SELECT pg_try_advisory_lock(hashtext(?))")) {
                stmt.setString(1, "tentativa:" + rotina);
                try (var rs = stmt.executeQuery()) {
                    rs.next();
                    if (!rs.getBoolean(1)) throw new SQLException("Rotina já está em execução: " + rotina);
                }
            }
            // Só recupera tentativas da mesma rotina após adquirir sua trava.
            executar(controle, """
                UPDATE processamento SET status='INTERROMPIDO', concluido_em=clock_timestamp(),
                    mensagem_erro='Executor anterior perdeu a conexão'
                WHERE rotina=? AND status='INICIADO'
                """, rotina);

            executar(controle, """
                INSERT INTO processamento(id,iniciado_em,status,entidade,tipo_disparo,rotina,fonte,categoria,
                    solicitado_por,executor_id,atividade_em,solicitacao_id)
                VALUES (?,clock_timestamp(),'INICIADO','CARGA',?,?,?,?,?,?,clock_timestamp(),?)
                """, id, "MANUAL", rotina, fonte, categoria,
                null, UUID.randomUUID(), null);
        } catch (SQLException e) {
            try (var stmt=controle.createStatement()) { stmt.execute("SELECT pg_advisory_unlock_all()"); }
            finally { controle.close(); }
            throw e;
        }
        atividade = Executors.newSingleThreadScheduledExecutor(r -> {
            var thread = new Thread(r, "atividade-carga");
            thread.setDaemon(true);
            return thread;
        });
        atividade.scheduleWithFixedDelay(() -> {
            synchronized (this) {
                if (concluida) return;
                try {
                    executar(controle, "UPDATE processamento SET atividade_em=clock_timestamp() WHERE id=?", id);
                } catch (SQLException e) {
                    System.err.println("Falha ao atualizar atividade da tentativa " + id);
                }
            }
        }, 30, 30, TimeUnit.SECONDS);
    }

    public static TentativaCarga iniciar(Connection conexao, String rotina, String fonte, String categoria) throws SQLException {
        return new TentativaCarga(conexao, rotina, fonte, categoria);
    }

    public void publicar(Connection destino, String tabela, UUID carga) throws SQLException {
        if (tabela != null) {
            if (!java.util.Set.of("novo_estoque_carga","novo_estoque_custo_carga",
                    "novo_forecast_demanda_carga").contains(tabela)) {
                throw new IllegalArgumentException("Tabela de carga inválida");
            }
            executar(destino, "UPDATE " + tabela + " SET processamento_id=? WHERE id=?", id, carga);
        }
        executar(destino, """
            UPDATE processamento SET status='CONCLUIDO',concluido_em=clock_timestamp(),
                atividade_em=clock_timestamp() WHERE id=?
            """, id);
    }

    public synchronized void confirmar() { concluida = true; }

    public void falhar(Exception e) {
        // Mensagens do driver podem conter URLs, SQL e credenciais.
        erro = e.getClass().getSimpleName();
        if (e instanceof SQLException sql && sql.getSQLState() != null) erro += " (SQLSTATE " + sql.getSQLState() + ")";
    }

    @Override
    public synchronized void close() throws SQLException {
        atividade.shutdownNow();
        try {
            if (!concluida) executar(controle, """
                UPDATE processamento SET status='FALHOU',concluido_em=clock_timestamp(),mensagem_erro=?
                WHERE id=? AND status='INICIADO'
                """, erro, id);
        } finally {
            // Conexões do pool precisam liberar explicitamente travas de sessão.
            try (var stmt=controle.createStatement()) { stmt.execute("SELECT pg_advisory_unlock_all()"); }
            finally { controle.close(); }
        }
    }

    private static void executar(Connection c, String sql, Object... valores) throws SQLException {
        try (var stmt=c.prepareStatement(sql)) {
            for (int i=0;i<valores.length;i++) stmt.setObject(i+1,valores[i]);
            stmt.executeUpdate();
        }
    }
}
