package com.aggregator.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class PollingConfig {
    @Value("${app.polling.n}")
    private int n;

    @Value("${app.polling.t}")
    private int t;

    @Bean(destroyMethod = "shutdown")
    public ExecutorService executorService() {
        return Executors.newFixedThreadPool(n);
    }

    public int getN() {
        return n;
    }

    public int getT() {
        return t;
    }
}
