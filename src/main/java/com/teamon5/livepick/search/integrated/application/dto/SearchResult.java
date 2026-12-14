package com.teamon5.livepick.search.integrated.application.dto;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.search.live.domain.model.LiveSummary;
import com.teamon5.livepick.search.shop.domain.model.ShopSummary;

public record SearchResult(PageResult<LiveSummary> lives, PageResult<ShopSummary> shops) {}
