package com.aggregator.scheduler;

import com.aggregator.config.PollingConfig;
import com.aggregator.config.properties.SourcesProperties;
import com.aggregator.config.properties.StorageProperties;
import com.aggregator.core.model.AggregatedItem;
import com.aggregator.core.source.ApiSource;
import com.aggregator.core.source.SourceException;
import com.aggregator.core.storage.Storage;
import com.aggregator.core.storage.StorageException;
import com.aggregator.core.storage.WriteMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class PollingScheduler {
    private static final Logger log = LoggerFactory.getLogger(PollingScheduler.class);

    private final ScheduledExecutorService executorService;
    private final SourcesProperties sourcesProperties;
    private final StorageProperties storageProperties;
    private final PollingConfig pollingConfig;
    private final List<ApiSource> sources;
    private final Map<String, Storage> storages;

    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    private final List<ScheduledFuture<?>> activeTasks = new CopyOnWriteArrayList<>();

    public PollingScheduler(ScheduledExecutorService executorService,
                            SourcesProperties sourcesProperties,
                            StorageProperties storageProperties,
                            PollingConfig pollingConfig,
                            List<ApiSource> sources,
                            @Qualifier("storagesByFormat") Map<String, Storage> storages) {
        this.executorService = executorService;
        this.sourcesProperties = sourcesProperties;
        this.storageProperties = storageProperties;
        this.pollingConfig = pollingConfig;
        this.sources = sources;
        this.storages = storages;
    }

    public synchronized void start(List<String> sourcesNames,
                      Map<String, List<Map<String, String>>> paramsBySource,
                      String format) {
        if (isRunning.get()) {
            throw new IllegalStateException("polling is already running");
        }

        Storage storage = format == null ? storages.get(storageProperties.getFormat()) : storages.get(format);
        if (storage == null) {
            throw new IllegalArgumentException("Unknown format: " + format);
        }

        for (String name : sourcesNames) {
            boolean exists = sources.stream().anyMatch(s -> s.getName().equals(name));
            if (!exists) throw new IllegalArgumentException("Unknown source name: " + name);
        }

        isRunning.set(true);
        log.info("Polling started. Threads: {}, Interval: {}s, Format: {}", pollingConfig.getN(), pollingConfig.getT(), format);

        for (ApiSource source : sources) {
            if (!sourcesNames.isEmpty() && !sourcesNames.contains(source.getName())) {
                continue;
            }

            List<Map<String, String>> paramSets = paramsBySource.getOrDefault(
                    source.getName(),
                    sourcesProperties.sourcesDefaultParams().get(source.getName())
            );

            if (paramSets == null) {
                Map<String, List<Map<String, String>>> defaultSources = sourcesProperties.sourcesDefaultParams();
                paramSets = defaultSources.get(source.getName());
            }

            if (paramSets == null || paramSets.isEmpty()) {
                log.warn("No params found for source {}. Using default empty map.", source.getName());
                paramSets = List.of(Map.of());
            }

            for (Map<String, String> params : paramSets) {
                ScheduledFuture<?> task = executorService.scheduleWithFixedDelay(
                        () -> pollTask(source, params, storage),
                        0,
                        pollingConfig.getT(),
                        TimeUnit.SECONDS
                );
                activeTasks.add(task);
            }
        }

        log.info("tasks successfully added");
    }

    public void pollTask(ApiSource source, Map<String, String> params, Storage storage) {
        try {
            log.info("[START] source={} params={}", source.getName(), params);
            long start = System.currentTimeMillis();

            List<AggregatedItem> items = source.fetch(params);
            storage.save(items, WriteMode.APPEND);

            long elapsed = System.currentTimeMillis() - start;
            log.info("[END] source={} params={} OK in {} ms", source.getName(), params, elapsed);

        } catch (SourceException | StorageException e) {
            log.error("[END] source={} params={} ERROR: {}", source.getName(), params, e.getMessage());
        }
    }

    public synchronized void stop() {
        if (!isRunning.get()) return;
        isRunning.set(false);
        log.info("Stopping polling scheduler");

        activeTasks.forEach(task -> task.cancel(true));
        activeTasks.clear();
        log.info("Polling stopped.");
    }

    public boolean isRunning() { return isRunning.get(); }
}
