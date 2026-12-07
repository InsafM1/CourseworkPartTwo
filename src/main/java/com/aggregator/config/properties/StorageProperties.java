package com.aggregator.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(Map<String, String> defaultStorage) {}
