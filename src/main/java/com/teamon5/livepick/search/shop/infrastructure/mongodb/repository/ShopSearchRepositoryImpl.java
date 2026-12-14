package com.teamon5.livepick.search.shop.infrastructure.mongodb.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.search.common.SearchKeyword;
import com.teamon5.livepick.search.shop.domain.model.ShopSummary;
import com.teamon5.livepick.search.shop.domain.repository.ShopSearchRepository;
import com.teamon5.livepick.search.shop.infrastructure.mongodb.document.ShopReadDocument;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShopSearchRepositoryImpl implements ShopSearchRepository {

  // shop-service의 ShopStatus.VISIBLE_TO_USER와 같게 유지한다.
  private static final List<String> VISIBLE_STATUSES = List.of("ACTIVE", "INACTIVE");
  private static final List<String> SEARCH_FIELDS = List.of("shopName", "shopDescription");

  private final MongoTemplate mongoTemplate;

  @Override
  public PageResult<ShopSummary> search(SearchKeyword keyword, int page, int size) {
    Criteria criteria = criteria(keyword);
    PageRequest pageRequest =
        PageRequest.of(page, size, Sort.by(Direction.DESC, "updatedAt", "shopId"));
    List<ShopSummary> content =
        mongoTemplate.find(new Query(criteria).with(pageRequest), ShopReadDocument.class).stream()
            .map(ShopSearchRepositoryImpl::toSummary)
            .toList();
    long total = mongoTemplate.count(new Query(criteria), ShopReadDocument.class);
    return PageResult.of(content, page, size, total);
  }

  private static Criteria criteria(SearchKeyword keyword) {
    List<Criteria> filters = new ArrayList<>();
    filters.add(Criteria.where("shopStatus").in(VISIBLE_STATUSES));
    keyword.regexes().forEach(regex -> filters.add(new Criteria().orOperator(
        SEARCH_FIELDS.stream()
            .map(field -> Criteria.where(field).regex(regex, "i"))
            .toList())));
    return new Criteria().andOperator(filters);
  }

  private static ShopSummary toSummary(ShopReadDocument shop) {
    return new ShopSummary(
        shop.shopUuid(),
        shop.shopName(),
        shop.shopDescription(),
        shop.shopStatus(),
        shop.subscriberCount() == null ? 0L : shop.subscriberCount());
  }
}
