package com.teamon5.livepick.search.shop.infrastructure.mongodb.document;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

// shop-service 소유 컬렉션의 일부 필드만 매핑한다. 저장하면 나머지 필드가 사라지므로 조회에만 쓴다.
@Document(collection = "shop_reads")
public record ShopReadDocument(
    // _id 는 숫자(shop-service)와 ObjectId(직접 넣은 데이터)가 섞여 있어 문자열로 읽는다.
    @Id String shopId,
    @Field("shop_uuid") String shopUuid,
    @Field("shop_name") String shopName,
    @Field("shop_description") String shopDescription,
    @Field("shop_status") String shopStatus,
    @Field("subscriber_count") Long subscriberCount,
    @Field("updated_at") Instant updatedAt) {}
