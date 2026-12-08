package com.medic.etl.service.forecast;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

final class SqlForecast {
    private SqlForecast() {}

    static String ler(String arquivo) throws IOException {
        return new ClassPathResource("novo-estoque/" + arquivo).getContentAsString(StandardCharsets.UTF_8);
    }
}
