package com.teamon5.livepick.search.shop.domain.model;

public record ShopSummary(
    String shopUuid,
    String shopName,
    String shopDescription,
    String shopStatus,
    long subscriberCount) {}
