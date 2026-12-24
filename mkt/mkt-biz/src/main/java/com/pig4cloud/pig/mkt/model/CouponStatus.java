package com.pig4cloud.pig.mkt.model;

/**
 * 优惠券状态：已发放、已核销、已过期。
 */
public enum CouponStatus {

	/** 已发放，未使用 */
	ISSUED,

	/** 已核销（下单使用） */
	USED,

	/** 已过期或作废 */
	EXPIRED

}