package com.medic.web.support;

import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.r2dbc.core.RowsFetchSpec;
import org.springframework.r2dbc.core.FetchSpec;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.*;
import java.util.function.BiFunction;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

/** Executa os mapeadores R2DBC e permite conferir os parâmetros enviados ao banco. */
public final class ReactiveDatabaseStub {
    public final DatabaseClient client = mock(DatabaseClient.class);
    public final DatabaseClient.GenericExecuteSpec query = mock(DatabaseClient.GenericExecuteSpec.class);
    public final Map<String,Object> bindings = new HashMap<>();
    public final List<String> statements = new ArrayList<>();
    public List<Map<String,Object>> data = new ArrayList<>();
    public final Map<String, List<Map<String,Object>>> respostasPorSql = new HashMap<>();
    private List<Map<String,Object>> dadosDaConsulta = data;
    public long updated = 1;

    @SuppressWarnings({"unchecked","rawtypes"})
    public ReactiveDatabaseStub() {
        when(client.sql(anyString())).thenAnswer(i -> {
            String sql = i.getArgument(0);
            statements.add(sql);
            dadosDaConsulta = respostasPorSql.entrySet().stream()
                .filter(e -> sql.contains(e.getKey())).map(Map.Entry::getValue).findFirst().orElse(data);
            return query;
        });
        when(query.bind(anyString(),any())).thenAnswer(i -> {bindings.put(i.getArgument(0),i.getArgument(1));return query;});
        when(query.bindNull(anyString(),any())).thenAnswer(i -> {bindings.put(i.getArgument(0),null);return query;});
        when(query.map(any(BiFunction.class))).thenAnswer(i -> {
            BiFunction<Row,RowMetadata,Object> mapper=i.getArgument(0);
            var mapped=new ArrayList<Object>();
            for(var values:dadosDaConsulta) {
                Row row=mock(Row.class);
                when(row.get(anyString(),any(Class.class))).thenAnswer(call -> values.get(call.getArgument(0)));
                when(row.get(anyString())).thenAnswer(call -> values.get(call.getArgument(0)));
                mapped.add(mapper.apply(row,mock(RowMetadata.class)));
            }
            RowsFetchSpec spec=mock(RowsFetchSpec.class);
            when(spec.all()).thenReturn(Flux.fromIterable(mapped));
            when(spec.one()).thenReturn(mapped.isEmpty()?Mono.empty():Mono.just(mapped.getFirst()));
            return spec;
        });
        FetchSpec<Map<String,Object>> fetch=mock(FetchSpec.class);
        when(query.fetch()).thenReturn(fetch);
        when(fetch.all()).thenAnswer(i -> Flux.fromIterable(data));
        when(fetch.one()).thenAnswer(i -> data.isEmpty()?Mono.empty():Mono.just(data.getFirst()));
        when(fetch.rowsUpdated()).thenAnswer(i -> Mono.just(updated));
    }

    public void row(Map<String,Object> values) { data=new ArrayList<>(List.of(new HashMap<>(values))); }
    public void rowsForStatement(String fragment, List<Map<String,Object>> rows) {
        respostasPorSql.put(fragment, new ArrayList<>(rows));
    }
    public String sql() { return statements.getLast(); }
}
