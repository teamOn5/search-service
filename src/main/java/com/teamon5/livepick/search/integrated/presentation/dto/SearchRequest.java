package com.teamon5.livepick.search.integrated.presentation.dto;

import com.msa.common.core.page.PageConstants;
import com.teamon5.livepick.search.integrated.application.dto.SearchType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SearchRequest(
    @NotBlank @Size(max = 20) String keyword,
    SearchType type,
    @PositiveOrZero Integer page,
    @Positive @Max(PageConstants.MAX_SIZE) Integer size) {

  public SearchRequest {
    type = type == null ? SearchType.ALL : type;
    page = page == null ? PageConstants.DEFAULT_PAGE : page;
    size = size == null ? PageConstants.DEFAULT_SIZE : size;
  }
}
