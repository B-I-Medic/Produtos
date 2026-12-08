# Operação do Forecast v2

O módulo ETL usa o cron individual de cada rotina em config_schedule. O horário inicial é às 7h e às 12h todos os dias, no fuso de São Paulo. As cargas são independentes e publicam o resultado em uma transação. Em caso de falha, a versão publicada daquela carga é preservada.

O ETL usa as conexões existentes de UFX, S00 e PostgreSQL. Para a IND, configure MYSQL_IND_HOST, MYSQL_IND_PORT, MYSQL_IND_DATABASE, MYSQL_IND_USER e MYSQL_IND_PASSWORD no ambiente do serviço. Para suspender o agendamento v2, configure ETL_FORECAST_V2_ENABLED=false.

O catálogo de segregados e a rotina de atualização da Anvisa continuam no ETL. A V47 remove exclusivamente as estruturas do forecast antigo. Em uma base nova, provisione o cadastro de municípios até a V34 antes de aplicar a V35, que vincula os estabelecimentos aos códigos IBGE.

# Carga manual de produtos

Depois de aplicar a V36, execute da raiz do projeto com Java 21. Use o driver PostgreSQL e o driver da origem no classpath. O driver DBMaker está em `libs/driver-dbmaker.jar`. Para IND, inclua o driver JDBC MySQL.

Configure `PRODUTOS_ORIGEM_URL`, `PRODUTOS_ORIGEM_USUARIO` e `PRODUTOS_ORIGEM_SENHA` para a fonte desejada. Configure `PRODUTOS_DESTINO_URL`, `PRODUTOS_DESTINO_USUARIO` e `PRODUTOS_DESTINO_SENHA` para o PostgreSQL do projeto.

```powershell
java -cp "<driver-postgresql>;<driver-origem>" database/sql/novo-estoque/CarregarCadastroProduto.java UFX
```

Use `UFX`, `S00` ou `IND` conforme as credenciais de origem. Cada execução lê a consulta completa da fonte. A carga é publicada em uma transação e os produtos que saíram do cadastro ficam inativos. A posição atual do cadastro pode ser conferida em `novo_estoque_produto` com `ativo = true`. Execute com um usuário de origem com acesso de leitura.

## Carga manual de posições de estoque

Depois de aplicar a V39, use as mesmas variáveis de conexão, apontando a origem para UFX, S00 ou IND conforme a carga. Execute da raiz do projeto.

```powershell
java -cp "<driver-postgresql>;libs/driver-dbmaker.jar" database/sql/novo-estoque/CarregarPosicaoEstoque.java UFX_INTERNO
java -cp "<driver-postgresql>;libs/driver-dbmaker.jar" database/sql/novo-estoque/CarregarPosicaoEstoque.java UFX_SEGREGADO
java -cp "<driver-postgresql>;libs/driver-dbmaker.jar" database/sql/novo-estoque/CarregarPosicaoEstoque.java UFX_VP
java -cp "<driver-postgresql>;libs/driver-dbmaker.jar" database/sql/novo-estoque/CarregarPosicaoEstoque.java S00_INTERNO
java -cp "<driver-postgresql>;libs/driver-dbmaker.jar" database/sql/novo-estoque/CarregarPosicaoEstoque.java S00_ARMAZENADO
java -cp "<driver-postgresql>;<driver-mysql>" database/sql/novo-estoque/CarregarPosicaoEstoque.java IND_INTERNO
```

Cada execução publica a posição da fonte e categoria selecionadas. Para S00 armazenado, as quatro unidades são extraídas separadamente e publicadas juntas. O município vem do estabelecimento que armazena o saldo e o titular vem do mapa de empresas.

A opção `S00_INTERNO` carrega o estoque próprio das unidades `01`, `21`, `41`, `61` e `99`. Cada unidade é titular da sua posição interna, com município do próprio estabelecimento. A unidade administrativa `99` participa apenas desta opção.

Após aplicar a V38, consulte `novo_estoque_posicao_atual`. Para o segregado UFX, a view resolve o município pelo vínculo ativo do catálogo no momento da leitura. Uma alteração no catálogo aparece sem recarregar o saldo, e posições sem município continuam visíveis. Consulte o cadastro de produto pela fonte, empresa e código, permitindo posições cujo cadastro de origem esteja ausente.

Use a V39 com esta versão do carregador. A opção `UFX_VP` executa dois SQLs e publica ambos em uma transação. O município vem do cliente vinculado ao vale. O número do vale fica na tabela de posições para conferência interna.

A opção `IND_INTERNO` publica juntas a Renova (`01`) e a Medfactor (`10`). O saldo é a soma de `K4QTDI` por empresa, produto e lote. O município vem da empresa titular no mapa da V35.

Para restaurar uma carga anterior, use só a conexão de destino e acrescente `restaurar <id-da-carga>` ao comando. A restauração troca a carga publicada em uma transação e mantém o histórico.

## Carga manual de custo médio

Depois de aplicar a V40, use as mesmas variáveis de conexão. Execute uma carga por fonte, com o driver correspondente.

```powershell
java -cp "<driver-postgresql>;<driver-origem>" database/sql/novo-estoque/CarregarCustoMedio.java UFX
```

Consulte `novo_estoque_posicao_valorada_atual` para ver a posição com o custo da carga publicada. O saldo armazenado na S00 usa o custo UFX ou IND do titular. O estoque próprio da Surgilog usa o custo da sua unidade S00. Um custo ausente aparece como `NULL`; um custo de origem igual a zero permanece zero.

O histórico guarda os valores por identificador e data da carga. A view de posição valorada informa também `custo_carga_id`. Para republicar a carga de custo anterior, acrescente `restaurar <id-da-carga>` ao comando da fonte.

## Conferência do estoque consolidado

A V41 cria `novo_estoque_detalhe_atual` para consultar a posição por lote e origem e `novo_estoque_consolidado_atual` para consultar os totais por município, titular, categoria, código de produto, Anvisa e unidade de estoque.

O detalhe usa o cadastro da fonte e empresa da posição. Nos totais, as descrições encontradas ficam em `descricoes_produto`. O saldo segregado sem vínculo aparece com município nulo. `valor_estoque_com_custo` soma as posições com custo conhecido, e `posicoes_sem_custo` indica quantas ficaram sem valor calculado.

## Consultas de demanda UFX

Gere as duas consultas com uma única data de referência no fuso `America/Sao_Paulo`. Execute cada SQL separadamente no UFX.

```powershell
$consultas = & ./database/sql/novo-estoque/GerarSqlDemandaUfx.ps1
$consultas[0].Sql
$consultas[1].Sql
```

Os modelos `ufx_demanda_por_produto_parte_*.sql` contêm os parâmetros de data preenchidos pelo script. O histórico vai dos 90 dias anteriores até ontem. A janela de aprovados começa na data de referência e inclui 30 dias.

Após aplicar a V42, a carga manual usa as mesmas variáveis de conexão descritas acima, com origem UFX.

```powershell
java -cp "<driver-postgresql>;libs/driver-dbmaker.jar" database/sql/novo-estoque/CarregarDemandaForecast.java
```

As duas partes são publicadas juntas. Para republicar uma carga anterior, use só a conexão de destino e acrescente `restaurar <id-da-carga>` ao comando. A V43 calcula a previsão a partir da carga publicada e cruza com o estoque vigente ou sem validade. Linhas de demanda sem correspondência no cadastro de municípios ficam na tabela de entrada para conferência.

## API do forecast

Os três endpoints aceitam os filtros globais `municipio` (IBGE), `anvisa` e `codigoProduto`. Repita um parâmetro para filtrar vários valores. A Anvisa aceita registros específicos, `SEM_ANVISA` para produtos sem registro e `COM_ANVISA` para qualquer registro preenchido.

- `GET /forecast/v2/municipios-anvisa` aceita `numeroPagina`, `tamanhoPagina` (até 200), `ordenarPor` (`MUNICIPIO`, `ANVISA`, `NECESSIDADE`, `ESTOQUE_TOTAL` ou `DEMANDA`) e `direcaoOrdenacao` (`ASC` ou `DESC`).
- `GET /forecast/v2/empresas` recebe `codigoIbge`, `anvisaGrupo` e `unidadeGrupo`. Passe `anvisaChave` e `unidadeChave` retornadas pela linha selecionada.
- `GET /forecast/v2/produtos` recebe as mesmas chaves mais `cnpjEmpresa`, retornado no nível de empresas.
- `GET /forecast/v2/produtos/indicadores` é chamado ao abrir o detalhe de um produto. Recebe `codigoIbge`, `anvisaGrupo`, `unidadeGrupo`, `cnpjEmpresa` e `codigoProduto`. Retorna `dataReferencia`, os três blocos em `consumo`, `tendenciaPorBloco`, `aprovados30Dias`, `aprovados7Dias` e `agenda7Dias`. A agenda começa na data de referência da carga, inclui esse dia e termina seis dias depois. A V45 e uma nova carga de demanda são necessárias para exibir a agenda. Em cargas anteriores à V45, `aprovados7Dias` e `agenda7Dias` são nulos.
- `GET /forecast/v2/cargas` informa as seis cargas de estoque e a carga de demanda em uso. Cada linha retorna `fonte`, `consulta`, `dataReferencia`, `referenciaEm` e `concluidaEm`. Apresente o horário de conclusão em `America/Sao_Paulo`. Cargas anteriores à V46 podem ter apenas a referência. Cargas restauradas preservam seus horários originais.

A partir da V46, o forecast considera apenas estoque e demanda do tipo `1` no cadastro da respectiva origem. Na UFX/S00, o tipo corresponde a Implantes e Descartáveis. Na IND, o tipo `1` é Produto Acabado.

Reenvie os filtros globais em cada expansão. Os retornos incluem `estoqueTotal`, `demanda` e `necessidade`. A necessidade é um saldo com sinal, calculado como estoque total menos demanda.

## API de realocação

As rotas abaixo exigem autenticação e ficam sob `/forecast/v2/realocacoes`.

- `GET /origens` recebe `codigoIbge`, `cnpj`, `codigoProduto`, `anvisa` e `unidade` do destino. Filtros opcionais: `produto=MESMO_CODIGO|OUTRO_CODIGO`, `empresaOrigem=TODOS|MESMO|OUTROS`, `municipioOrigem=TODOS|MESMO|OUTROS` e `disponibilidade=COM_ESTOQUE|SOMENTE_COM_SOBRA`. Os primeiros valores são os padrões. A busca inclui origens com cobertura parcial.
- `POST /simulacao` recebe `{"itens":[{"token":"<token da origem>","quantidade":14}]}`. Mantenha os itens de todos os destinos no mesmo pedido. O retorno mostra as retiradas, as entradas e a necessidade simulada de cada posição.
- `POST /relatorios` recebe os mesmos `itens` mais `nome`. Salva a simulação com um ID, a data, a hora e o autor autenticado.
- `GET /relatorios` lista os relatórios do usuário, com `numeroPagina` e `tamanhoPagina` opcionais. `GET /relatorios/{id}` abre um relatório do mesmo usuário.
- `DELETE /relatorios/{id}` exclui um relatório do usuário autenticado. Retorna `204` sem corpo em caso de sucesso e `404` quando o relatório não existe ou pertence a outro usuário.

O token retornado pela busca identifica a origem, o destino e os saldos daquela consulta. Envie-o junto da quantidade escolhida, sem alteração. A API reaplica os limites ao salvar. Os saldos permanecem os da consulta usada na montagem. O relatório salvo é somente leitura e não altera o forecast nem movimenta ou reserva estoque.


# Controle de tentativas e agendamentos

As migrations V53 e V54 registram tentativas em processamento, inclusive falhas que desfazem a importação. Cargas anteriores podem ter processamento_id vazio.

Cada rotina tem cron próprio em config_schedule. O ETL reavalia os crons a cada 15 segundos, no fuso America/Sao_Paulo. A configuração inicial é 7h e 12h diariamente para as cargas e o catálogo, e 7h de segunda a sexta para a limpeza. Falhas aguardam o próximo cron. Disparos manuais são consultados a cada 5 segundos.

GET /schedule/execucoes apresenta a última tentativa, último sucesso, duração e próxima execução. GET /schedule/{id}/processamentos apresenta o histórico paginado. Para ordenar, envie ordenarPor=inicio|fim|status junto com direcaoOrdenacao=ASC|DESC. USER, MASTER e ADMIN podem consultar.

ADMIN pode chamar POST /schedule/{id}/executar. A resposta 202 contém o ID da solicitação, consultável em GET /schedule/solicitacoes/{id}. Uma solicitação concorrente retorna 409. As APIs existentes de cron e ativação continuam disponíveis.

A limpeza remove tentativas encerradas e cargas inativas há mais de 3 dias. Toda carga ativa preserva seu processamento e seus dados, independentemente da idade. A exclusão da carga inativa remove seus dados e o processamento elegível na mesma transação. A Anvisa conserva suas cargas anteriores até essa limpeza.

Tentativas interrompidas são verificadas a cada minuto. A recuperação exige atividade vencida há 2 minutos e confirmação de que a trava PostgreSQL foi liberada. A mesma rotina tem proteção contra concorrência entre instâncias e cargas manuais.
