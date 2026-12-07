package com.aggregator.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.storage.default-storage")
public class StorageProperties {
    private String format;

    private String filePath;

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}