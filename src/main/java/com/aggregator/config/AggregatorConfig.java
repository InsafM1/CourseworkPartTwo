package com.aggregator.config;

import com.aggregator.core.aggregation.Aggregator;
import com.aggregator.core.source.ApiSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class AggregatorConfig {
    @Bean
    public Aggregator aggregator(List<ApiSource> sources) {
        return new Aggregator(sources);
    }
}
