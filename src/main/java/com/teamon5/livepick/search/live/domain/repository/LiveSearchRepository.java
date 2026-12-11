package com.teamon5.livepick.search.live.domain.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.search.common.SearchKeyword;
import com.teamon5.livepick.search.live.domain.model.LiveSummary;

public interface LiveSearchRepository {

  PageResult<LiveSummary> search(SearchKeyword keyword, int page, int size);
}
