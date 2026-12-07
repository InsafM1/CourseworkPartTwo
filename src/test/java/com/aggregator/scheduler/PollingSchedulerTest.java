package com.aggregator.scheduler;

import com.aggregator.config.PollingConfig;
import com.aggregator.config.properties.SourcesProperties;
import com.aggregator.config.properties.StorageProperties;
import com.aggregator.core.model.AggregatedItem;
import com.aggregator.core.source.ApiSource;
import com.aggregator.core.storage.Storage;
import com.aggregator.core.storage.WriteMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PollingSchedulerTest {

    @Mock
    private ApiSource mockSource;
    @Mock
    private Storage mockStorage;
    @Mock
    private SourcesProperties sourcesProperties;
    @Mock
    private StorageProperties storageProperties;
    @Mock
    private PollingConfig pollingConfig;

    private PollingScheduler scheduler;
    private ScheduledExecutorService executorService;

    @BeforeEach
    void setUp() {
        executorService = Executors.newScheduledThreadPool(2);

        when(pollingConfig.getN()).thenReturn(2);
        when(pollingConfig.getT()).thenReturn(1);
        when(storageProperties.getFormat()).thenReturn("json");

        when(mockSource.getName()).thenReturn("open-meteo");

        scheduler = new PollingScheduler(
                executorService,
                sourcesProperties,
                storageProperties,
                pollingConfig,
                List.of(mockSource),
                Map.of("json", mockStorage)
        );
    }

    @AfterEach
    void tearDown() {
        scheduler.stop();
        executorService.shutdownNow();
    }

    @Test
    void start_ShouldRunTaskAndSaveData() {
        when(mockSource.fetch(any())).thenReturn(List.of(
                new AggregatedItem("open-meteo", "title", Map.of(), null)
        ));

        scheduler.start(List.of("open-meteo"), Map.of(), "json");

        assertTrue(scheduler.isRunning());

        await().atMost(3, TimeUnit.SECONDS).untilAsserted(() -> {
            verify(mockSource, atLeastOnce()).fetch(any());
            verify(mockStorage, atLeastOnce()).save(anyList(), eq(WriteMode.APPEND));
        });
    }

    @Test
    void start_WhenAlreadyRunning_ShouldThrowException() {
        when(mockSource.fetch(any())).thenReturn(List.of());
        scheduler.start(List.of("open-meteo"), Map.of(), "json");

        assertThrows(IllegalStateException.class, () -> {
            scheduler.start(List.of("open-meteo"), Map.of(), "json");
        });
    }

    @Test
    void start_WithInvalidFormat_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            scheduler.start(List.of("open-meteo"), Map.of(), "xml");
        });
    }
}
