package com.aggregator.config;

import com.aggregator.core.http.HttpClientWrapper;
import com.aggregator.core.http.JavaHttpClientWrapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class HttpConfig {
    @Bean
    public HttpClientWrapper httpClientWrapper(@Value("${app.http.time-out}") int second) {
        return new JavaHttpClientWrapper(Duration.ofSeconds(second));
    }
}
