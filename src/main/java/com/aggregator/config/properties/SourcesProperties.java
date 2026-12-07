package com.aggregator.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "app.sources")
public record SourcesProperties(
  Map<String, List<Map<String, String>>> sourcesDefaultParams
) {}
