package com.pig4cloud.pig.order.model;

/**
 * 订单状态机：待支付 → 已支付 → 已发货 → 已完成；仅待支付可取消。
 * 非法流转（如 PENDING_PAYMENT 直接 ship）抛 BusinessException。
 */
public enum OrderStatus {

	/** 待支付（下单成功初始态） */
	PENDING_PAYMENT("待支付"),

	/** 已支付 */
	PAID("已支付"),

	/** 已发货 */
	SHIPPED("已发货"),

	/** 已完成（确认收货） */
	COMPLETED("已完成"),

	/** 已取消（仅待支付可取消） */
	CANCELLED("已取消");

	private final String label;

	OrderStatus(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}