package com.pig4cloud.pig.mkt.model;

import java.time.Instant;
import java.util.Set;

/**
 * 营销活动：优惠券活动的定义，含投放范围与门槛。
 */
public record MarketingCampaign(long id, String name, String couponType, long amount, long threshold, long totalQuota,
		Set<String> targetEventTypes, Instant createdAt) {
}