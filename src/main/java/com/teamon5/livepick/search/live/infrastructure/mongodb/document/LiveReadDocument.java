package com.teamon5.livepick.search.live.infrastructure.mongodb.document;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// live-service 소유 컬렉션의 일부 필드만 매핑한다. 저장하면 나머지 필드가 사라지므로 조회에만 쓴다.
@Document(collection = "live_reads")
public record LiveReadDocument(
    @Id UUID liveUuid,
    String title,
    String description,
    String status,
    String category,
    List<String> hashtags,
    Thumbnail thumbnail,
    Shop shop,
    Instant scheduledStartAt,
    Instant startedAt,
    Instant createdAt) {

  public record Thumbnail(String url) {}

  public record Shop(UUID shopUuid, String name) {}
}
