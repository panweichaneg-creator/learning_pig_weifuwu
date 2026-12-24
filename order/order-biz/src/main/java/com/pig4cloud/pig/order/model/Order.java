package com.pig4cloud.pig.order.model;

import java.time.Instant;

/**
 * 订单头：orderNo 全组唯一（ORD + yyyyMMdd + 6位流水），couponId 可空。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
public record Order(long id, String orderNo, long userId, OrderStatus status, long totalAmount, Long couponId,
		Instant createdAt) {

}