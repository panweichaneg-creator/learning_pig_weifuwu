package com.pig4cloud.pig.mkt.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

/**
 * 创建营销活动的请求体。
 */
public record CreateCampaignRequest(@NotBlank String name, @NotBlank String couponType, @NotNull @Positive long amount,
		@NotNull @Positive long threshold, @NotNull @Positive long totalQuota, Set<String> targetEventTypes) {
}