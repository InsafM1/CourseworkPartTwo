package com.aggregator.controller;

import com.aggregator.config.PollingConfig;
import com.aggregator.scheduler.PollingScheduler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PollingController.class)
class PollingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PollingScheduler scheduler;

    @MockitoBean
    private PollingConfig pollingConfig;

    @Test
    void startPolling_ShouldReturn200() throws Exception {
        doNothing().when(scheduler).start(anyList(), anyMap(), eq("json"));

        mockMvc.perform(post("/polling/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sources\": [\"open-meteo\"], \"format\": \"json\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("polling started successfully"));

        verify(scheduler, times(1)).start(anyList(), anyMap(), eq("json"));
    }

    @Test
    void startPolling_WhenAlreadyRunning_ShouldReturn409() throws Exception {
        doThrow(new IllegalStateException("polling is already running"))
                .when(scheduler).start(anyList(), anyMap(), any());

        mockMvc.perform(post("/polling/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("polling is already running"));
    }

    @Test
    void stopPolling_ShouldReturn200() throws Exception {
        mockMvc.perform(post("/polling/stop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("polling stopped successfully"));

        verify(scheduler).stop();
    }

    @Test
    void getStatus_ShouldReturnStatus() throws Exception {
        when(scheduler.isRunning()).thenReturn(true);
        when(pollingConfig.getN()).thenReturn(4);
        when(pollingConfig.getT()).thenReturn(10);

        mockMvc.perform(get("/polling/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message.running").value(true))
                .andExpect(jsonPath("$.message.n").value(4))
                .andExpect(jsonPath("$.message.t").value(10));
    }
}
