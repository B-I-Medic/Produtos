package com.medic.etl.service.forecast;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

/** Simula uma extração JDBC mantendo separadas a transação dos dados e a conexão de controle. */
final class JdbcLoadFixture {
    final DataSource destination=mock(DataSource.class);
    final DataSource source=mock(DataSource.class);
    final Connection control=mock(Connection.class);
    final Connection data=mock(Connection.class);
    final Connection origin=mock(Connection.class);
    final Map<String,Object> values=new HashMap<>();
    final List<String> statements=new ArrayList<>();
    final List<Map<Integer,Object>> batches=new ArrayList<>();
    final List<Command> commands=new ArrayList<>();
    int rows=1;
    int published=1;
    boolean locked=true;
    boolean mapped=true;
    Boolean activeSchedule;
    boolean due=true;
    boolean lockedRecovery=true;

    JdbcLoadFixture() throws Exception {
        values.put("codigo_empresa","01");
        values.put("codigo_produto","P1");
        values.put("cadastro_origem","01");
        values.put("descricao","Produto");
        values.put("anvisa","123");
        values.put("unidade_estoque","UN");
        values.put("codigo_tipo","1");
        values.put("descricao_tipo","Acabado");
        values.put("topico","1");
        values.put("codigo_lote_interno"," lote ");
        values.put("codigo_lote_fabricante"," fabricante ");
        values.put("ano_validade",2028);
        values.put("mes_validade",1);
        values.put("dia_validade",1);
        values.put("codigo_local_segregado",4001);
        values.put("codigo_ibge",3550308);
        values.put("numero_vale","10");
        values.put("quantidade",BigDecimal.TEN);
        values.put("custo_unitario",new BigDecimal("3.5"));
        values.put("consumo_bloco_1",BigDecimal.ONE);
        values.put("consumo_bloco_2",BigDecimal.ONE);
        values.put("consumo_bloco_3",BigDecimal.ONE);
        values.put("quantidade_orcamentos_aprovados",BigDecimal.ONE);
        values.put("data_aprovada",20261209);
        when(destination.getConnection()).thenReturn(control,data);
        when(source.getConnection()).thenReturn(origin);
        for(var c:List.of(control,data)) {
            when(c.prepareStatement(anyString())).thenAnswer(i->prepared(i.getArgument(0)));
            var stmt=mock(Statement.class);
            when(c.createStatement()).thenReturn(stmt);
        }
        when(origin.createStatement()).thenAnswer(i-> {
            var stmt=mock(Statement.class);
            when(stmt.executeQuery(anyString())).thenAnswer(call->rows(rows));
            return stmt;
        });
    }

    private PreparedStatement prepared(String sql) throws Exception {
        statements.add(sql);
        var stmt=mock(PreparedStatement.class);
        var params=new HashMap<Integer,Object>();
        commands.add(new Command(sql,params));
        doAnswer(i->{params.put(i.getArgument(0),i.getArgument(1));return null;}).when(stmt).setObject(anyInt(),any());
        doAnswer(i->{params.put(i.getArgument(0),i.getArgument(1));return null;}).when(stmt).setString(anyInt(),nullable(String.class));
        doAnswer(i->{params.put(i.getArgument(0),i.getArgument(1));return null;}).when(stmt).setInt(anyInt(),anyInt());
        doAnswer(i->{params.put(i.getArgument(0),i.getArgument(1));return null;}).when(stmt).setBigDecimal(anyInt(),nullable(BigDecimal.class));
        doAnswer(i->{batches.add(new HashMap<>(params));return null;}).when(stmt).addBatch();
        when(stmt.executeUpdate()).thenAnswer(i->sql.contains("SET publicada = true")?published:1);
        when(stmt.executeQuery()).thenAnswer(i-> {
            if(sql.contains("FROM agendamento_rotina")) {
                var rs=mock(ResultSet.class);
                when(rs.next()).thenReturn(activeSchedule != null,false);
                when(rs.getBoolean("ativo")).thenReturn(Boolean.TRUE.equals(activeSchedule));
                when(rs.getString("cron")).thenReturn("0 * * * * *");
                var now=java.time.OffsetDateTime.now();
                when(rs.getObject("agora",java.time.OffsetDateTime.class)).thenReturn(now);
                when(rs.getObject("ultima_verificacao",java.time.OffsetDateTime.class))
                    .thenReturn(due ? now.minusMinutes(1) : now.plusMinutes(1));
                return rs;
            }
            if(sql.contains("pg_try_advisory_xact_lock")) {
                var rs=mock(ResultSet.class);
                when(rs.next()).thenReturn(true,false);
                when(rs.getBoolean(1)).thenReturn(lockedRecovery);
                return rs;
            }
            if(sql.contains("pg_try_advisory_lock")) {
                var rs=mock(ResultSet.class);
                when(rs.next()).thenReturn(true,false);when(rs.getBoolean(1)).thenReturn(locked);return rs;
            }
            var rs=mock(ResultSet.class);
            if(sql.contains("SELECT view_produto")) {
                when(rs.next()).thenReturn(mapped,true,false);
                when(rs.getString(1)).thenReturn("SYSADM.VETEPR01","dbrnv.erpr01ms");
            }
            return rs;
        });
        return stmt;
    }

    private ResultSet rows(int count) throws Exception {
        var rs=mock(ResultSet.class);
        var counter=new AtomicInteger();
        var wasNull=new boolean[]{false};
        when(rs.next()).thenAnswer(i->counter.getAndIncrement()<count);
        when(rs.getString(anyString())).thenAnswer(i-> {
            Object v=values.get(i.getArgument(0));wasNull[0]=v==null;return v==null?null:v.toString();
        });
        when(rs.getInt(anyString())).thenAnswer(i-> {
            Object v=values.get(i.getArgument(0));wasNull[0]=v==null;
            return v==null?0:v instanceof Number n?n.intValue():Integer.parseInt(v.toString());
        });
        when(rs.getBigDecimal(anyString())).thenAnswer(i->values.get(i.getArgument(0)));
        when(rs.wasNull()).thenAnswer(i->wasNull[0]);
        return rs;
    }

    record Command(String sql,Map<Integer,Object> parameters) {}
}
