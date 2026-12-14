package com.teamon5.livepick.search.integrated;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class SearchApiTest {

  private static final UUID LIVE_ID = UUID.fromString("0193a000-0000-7000-8000-000000000001");
  private static final UUID SHOP_ID = UUID.fromString("0193a000-0000-7000-8000-0000000000aa");

  @Container
  @ServiceConnection
  static final MongoDBContainer MONGO = new MongoDBContainer("mongo:8.0");

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private MongoTemplate mongoTemplate;

  @BeforeEach
  void setUp() {
    mongoTemplate.getCollection("live_reads").deleteMany(new Document());
    mongoTemplate.getCollection("shop_reads").deleteMany(new Document());
  }

  @Test
  void 제목_중간과_해시태그와_쇼핑몰명으로_라이브를_찾는다() throws Exception {
    saveLive(LIVE_ID, "여름 원 피스 특가", "RUNNING", false);

    for (String keyword : List.of("원피스", "#린넨", "바다상", "SALE", "여름 바다")) {
      mockMvc.perform(get("/api/v1/search").param("keyword", keyword))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.data.lives.totalElements").value(1))
          .andExpect(jsonPath("$.data.lives.content[0].liveId").value(LIVE_ID.toString()))
          .andExpect(jsonPath("$.data.lives.content[0].shopUuid").value(SHOP_ID.toString()));
    }
  }

  @Test
  void 삭제되거나_취소된_라이브는_제외한다() throws Exception {
    saveLive(UUID.randomUUID(), "원피스 삭제", "CREATED", true);
    saveLive(UUID.randomUUID(), "원피스 취소", "CANCELED", false);

    mockMvc.perform(get("/api/v1/search").param("keyword", "원피스"))
        .andExpect(jsonPath("$.data.lives.totalElements").value(0));
  }

  @Test
  void 노출_상태의_쇼핑몰만_찾는다() throws Exception {
    saveShop(1L, "바다상점", "ACTIVE");
    saveShop(2L, "바다창고", "INACTIVE");
    saveShop(3L, "바다대기", "PENDING");
    saveShop(4L, "바다정지", "SUSPENDED");

    mockMvc.perform(get("/api/v1/search").param("keyword", "바다").param("type", "SHOP"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.lives").doesNotExist())
        .andExpect(jsonPath("$.data.shops.totalElements").value(2))
        .andExpect(jsonPath("$.data.shops.content[0].shopUuid").value("shop-2"));
  }

  @Test
  void 페이지_크기만큼_나눠_반환한다() throws Exception {
    saveShop(1L, "바다상점", "ACTIVE");
    saveShop(2L, "바다창고", "ACTIVE");

    mockMvc.perform(get("/api/v1/search")
            .param("keyword", "바다").param("page", "1").param("size", "1"))
        .andExpect(jsonPath("$.data.shops.content[0].shopUuid").value("shop-1"))
        .andExpect(jsonPath("$.data.shops.totalElements").value(2));
  }

  @Test
  void 연관어로_찾고_중복_없이_기존_정렬과_페이지를_유지한다() throws Exception {
    saveLive(LIVE_ID, "핑크 드레스", "RUNNING", false);
    saveShop(1L, "분홍 핑크 상점", "ACTIVE");
    saveShop(2L, "핑크창고", "ACTIVE");
    saveShop(3L, "공주 공주", "ACTIVE");
    saveShop(4L, "파랑상점", "ACTIVE");
    saveShop(5L, "핑크대기", "PENDING");

    mockMvc.perform(get("/api/v1/search").param("keyword", "분홍").param("size", "2"))
        .andExpect(jsonPath("$.data.lives.totalElements").value(1))
        .andExpect(jsonPath("$.data.shops.totalElements").value(3))
        .andExpect(jsonPath("$.data.shops.content[0].shopUuid").value("shop-3"))
        .andExpect(jsonPath("$.data.shops.content[1].shopUuid").value("shop-2"));
    mockMvc.perform(get("/api/v1/search")
            .param("keyword", "분홍").param("size", "2").param("page", "1"))
        .andExpect(jsonPath("$.data.shops.content.length()").value(1))
        .andExpect(jsonPath("$.data.shops.content[0].shopUuid").value("shop-1"));
    mockMvc.perform(get("/api/v1/search").param("keyword", "원피스"))
        .andExpect(jsonPath("$.data.lives.totalElements").value(1));
    mockMvc.perform(get("/api/v1/search").param("keyword", "분홍 상점").param("type", "SHOP"))
        .andExpect(jsonPath("$.data.shops.totalElements").value(1));
  }

  @Test
  void 잘못된_요청은_400() throws Exception {
    mockMvc.perform(get("/api/v1/search")).andExpect(status().isBadRequest());
    mockMvc.perform(get("/api/v1/search").param("keyword", "#"))
        .andExpect(status().isBadRequest());
    mockMvc.perform(get("/api/v1/search").param("keyword", "가".repeat(21)))
        .andExpect(status().isBadRequest());
    mockMvc.perform(get("/api/v1/search").param("keyword", "바다").param("type", "PRODUCT"))
        .andExpect(status().isBadRequest());
    mockMvc.perform(get("/api/v1/search").param("keyword", "바다").param("size", "101"))
        .andExpect(status().isBadRequest());
  }

  // live-service가 저장하는 형태를 그대로 넣어 매핑을 확인한다.
  private void saveLive(UUID liveId, String title, String status, boolean deleted) {
    mongoTemplate.getCollection("live_reads").insertOne(new Document("_id", liveId)
        .append("status", status)
        .append("title", title)
        .append("description", "Summer Sale")
        .append("category", "FASHION")
        .append("hashtags", List.of("린넨"))
        .append("shop", new Document("shopUuid", SHOP_ID)
            .append("name", "바다상점")
            .append("status", "ACTIVE"))
        .append("scheduledStartAt", new Date())
        .append("deleted", deleted)
        .append("createdAt", new Date())
        .append("_class",
            "com.teamon5.livepick.live.infrastructure.mongodb.document.LiveReadDocument"));
  }

  private void saveShop(Long shopId, String name, String status) {
    mongoTemplate.getCollection("shop_reads").insertOne(new Document("_id", shopId)
        .append("shop_uuid", "shop-" + shopId)
        .append("shop_name", name)
        .append("shop_description", "설명")
        .append("shop_status", status)
        .append("subscriber_count", 3L)
        .append("updated_at", new Date(shopId * 1000))
        .append("_class", "com.teamon5.livepick.shop.document.ShopListRead"));
  }
}
