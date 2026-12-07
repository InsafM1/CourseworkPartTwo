package com.aggregator.config;

import com.aggregator.core.storage.CsvStorage;
import com.aggregator.core.storage.JsonStorage;
import com.aggregator.core.storage.Storage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.Map;

@Configuration
public class StorageConfig {
    @Bean
    public JsonStorage jsonStorage(@Value("${app.storage.path.json-file}") String path, ObjectMapper mapper) {
        return new JsonStorage(Path.of(path), mapper);
    }

    @Bean
    public CsvStorage csvStorage(@Value("${app.storage.path.csv-file}") String path, ObjectMapper mapper) {
        return new CsvStorage(Path.of(path), mapper);
    }

    @Bean
    public Map<String, Storage> storagesByFormat(JsonStorage jsonStorage, CsvStorage csvStorage) {
        return Map.of("json", jsonStorage, "csv",  csvStorage);
    }
}