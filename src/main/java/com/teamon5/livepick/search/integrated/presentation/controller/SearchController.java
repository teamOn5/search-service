package com.teamon5.livepick.search.integrated.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.search.integrated.application.dto.SearchResult;
import com.teamon5.livepick.search.integrated.application.service.SearchService;
import com.teamon5.livepick.search.integrated.presentation.dto.SearchRequest;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

  private final SearchService searchService;

  @GetMapping
  @Operation(summary = "라이브·쇼핑몰 통합 검색")
  public ResponseEntity<ApiResponse<SearchResult>> search(
      @Valid @ModelAttribute @ParameterObject SearchRequest request) {
    return ApiResponses.ok(searchService.search(
        request.keyword(), request.type(), request.page(), request.size()));
  }
}
