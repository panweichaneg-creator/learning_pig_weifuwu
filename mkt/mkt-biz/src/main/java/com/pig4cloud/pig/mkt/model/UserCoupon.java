package com.pig4cloud.pig.mkt.model;

import java.time.Instant;

/**
 * 用户优惠券（券实例）。
 */
public record UserCoupon(long id, long campaignId, String userId, String couponCode, CouponStatus status,
		Instant issuedAt) {
}