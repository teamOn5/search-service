package com.teamon5.livepick.search.live.infrastructure.mongodb.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.search.common.SearchKeyword;
import com.teamon5.livepick.search.live.domain.model.LiveSummary;
import com.teamon5.livepick.search.live.domain.repository.LiveSearchRepository;
import com.teamon5.livepick.search.live.infrastructure.mongodb.document.LiveReadDocument;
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
public class LiveSearchRepositoryImpl implements LiveSearchRepository {

  private static final List<String> SEARCH_FIELDS =
      List.of("title", "description", "hashtags", "shop.name");

  private final MongoTemplate mongoTemplate;

  @Override
  public PageResult<LiveSummary> search(SearchKeyword keyword, int page, int size) {
    Criteria criteria = criteria(keyword);
    PageRequest pageRequest =
        PageRequest.of(page, size, Sort.by(Direction.DESC, "createdAt", "liveUuid"));
    List<LiveSummary> content =
        mongoTemplate.find(new Query(criteria).with(pageRequest), LiveReadDocument.class).stream()
            .map(LiveSearchRepositoryImpl::toSummary)
            .toList();
    long total = mongoTemplate.count(new Query(criteria), LiveReadDocument.class);
    return PageResult.of(content, page, size, total);
  }

  // 노출 조건은 live-service 시청자 목록 조회와 같게 유지한다.
  private static Criteria criteria(SearchKeyword keyword) {
    List<Criteria> filters = new ArrayList<>();
    filters.add(Criteria.where("deleted").is(false));
    filters.add(Criteria.where("status").ne("CANCELED"));
    keyword.regexes().forEach(regex -> filters.add(new Criteria().orOperator(
        SEARCH_FIELDS.stream()
            .map(field -> Criteria.where(field).regex(regex, "i"))
            .toList())));
    return new Criteria().andOperator(filters);
  }

  private static LiveSummary toSummary(LiveReadDocument live) {
    return new LiveSummary(
        live.liveUuid(),
        live.title(),
        live.description(),
        live.status(),
        live.category(),
        live.hashtags() == null ? List.of() : live.hashtags(),
        live.thumbnail() == null ? null : live.thumbnail().url(),
        live.shop() == null ? null : live.shop().shopUuid(),
        live.shop() == null ? null : live.shop().name(),
        live.scheduledStartAt(),
        live.startedAt());
  }
}
