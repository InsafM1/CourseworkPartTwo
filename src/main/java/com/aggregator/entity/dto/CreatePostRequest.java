package com.aggregator.entity.dto;

import java.util.List;
import java.util.Map;

public record CreatePostRequest(
        List<String> sources,
        Map<String, List<Map<String, String>>> params,
        String format
) {}
