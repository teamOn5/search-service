package com.teamon5.livepick.search.shop.domain.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.search.common.SearchKeyword;
import com.teamon5.livepick.search.shop.domain.model.ShopSummary;

public interface ShopSearchRepository {

  PageResult<ShopSummary> search(SearchKeyword keyword, int page, int size);
}
