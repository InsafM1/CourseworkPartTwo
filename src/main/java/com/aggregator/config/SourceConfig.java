package com.aggregator.config;

import com.aggregator.core.http.HttpClientWrapper;
import com.aggregator.core.source.frankfurter.FrankfurterSource;
import com.aggregator.core.source.jsonplaceholder.JsonPlaceholderSource;
import com.aggregator.core.source.openmeteo.OpenMeteoSource;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SourceConfig {
    @Bean
    public FrankfurterSource frankfurterSource(HttpClientWrapper http, ObjectMapper mapper) {
        return new FrankfurterSource(http, mapper);
    }

    @Bean
    public JsonPlaceholderSource jsonPlaceholderSource(HttpClientWrapper http, ObjectMapper mapper) {
        return new JsonPlaceholderSource(http, mapper);
    }

    @Bean
    public OpenMeteoSource openMeteoSource(HttpClientWrapper http, ObjectMapper mapper) {
        return new OpenMeteoSource(http, mapper);
    }
}
