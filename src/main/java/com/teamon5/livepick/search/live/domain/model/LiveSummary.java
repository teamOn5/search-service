package com.teamon5.livepick.search.live.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LiveSummary(
    UUID liveId,
    String title,
    String description,
    String status,
    String category,
    List<String> hashtags,
    String thumbnailUrl,
    UUID shopUuid,
    String shopName,
    Instant scheduledStartAt,
    Instant startedAt) {}
