package com.aggregator.controller;

import com.aggregator.core.model.AggregatedItem;
import com.aggregator.core.storage.Storage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DataController.class)
class DataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean(name = "jsonStorage")
    private Storage jsonStorage;

    @MockitoBean(name = "csvStorage")
    private Storage csvStorage;

    @TestConfiguration
    static class TestConfig {
        @Bean(name = "storagesByFormat")
        public Map<String, Storage> storagesByFormat(Storage jsonStorage, Storage csvStorage) {
            return Map.of("json", jsonStorage, "csv", csvStorage);
        }
    }

    @Test
    void getData_ShouldReturnJson() throws Exception {
        AggregatedItem item = new AggregatedItem("open-meteo", "title", Map.of(), Instant.now());
        when(jsonStorage.load()).thenReturn(List.of(item));

        mockMvc.perform(get("/data?format=json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message[0].source").value("open-meteo"));
    }

    @Test
    void getData_WithSourceFilter() throws Exception {
        AggregatedItem item = new AggregatedItem("open-meteo", "title", Map.of(), Instant.now());
        when(jsonStorage.loadBySource("open-meteo")).thenReturn(List.of(item));

        mockMvc.perform(get("/data?format=json&source=open-meteo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message[0].source").value("open-meteo"));
    }

    @Test
    void getData_InvalidFormat_ShouldReturn400() throws Exception {
        mockMvc.perform(get("/data?format=xml"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unknown format: xml"));
    }
}
