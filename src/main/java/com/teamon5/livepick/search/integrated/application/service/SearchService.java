package com.teamon5.livepick.search.integrated.application.service;

import com.teamon5.livepick.search.common.SearchKeyword;
import com.teamon5.livepick.search.common.SynonymDictionary;
import com.teamon5.livepick.search.integrated.application.dto.SearchResult;
import com.teamon5.livepick.search.integrated.application.dto.SearchType;
import com.teamon5.livepick.search.live.domain.repository.LiveSearchRepository;
import com.teamon5.livepick.search.shop.domain.repository.ShopSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

@Service
@EnableConfigurationProperties(SynonymDictionary.class)
@RequiredArgsConstructor
public class SearchService {

  private final LiveSearchRepository liveSearchRepository;
  private final ShopSearchRepository shopSearchRepository;
  private final SynonymDictionary synonymDictionary;

  public SearchResult search(String rawKeyword, SearchType type, int page, int size) {
    SearchKeyword keyword = SearchKeyword.from(rawKeyword).expand(synonymDictionary);
    return new SearchResult(
        type == SearchType.SHOP ? null : liveSearchRepository.search(keyword, page, size),
        type == SearchType.LIVE ? null : shopSearchRepository.search(keyword, page, size));
  }
}
