package com.pig4cloud.pig.scm.model;

/**
 * 采购单状态机：PENDING(待审) → APPROVED(已审) → RECEIVED(已收货)；
 * PENDING 可直接 CANCELLED(取消)。其余流转非法，由服务层拒绝。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
public enum PurchaseOrderStatus {

	/** 待审批 */
	PENDING,

	/** 已审批，等待收货 */
	APPROVED,

	/** 已收货验收完成 */
	RECEIVED,

	/** 已取消（仅 PENDING 可取消） */
	CANCELLED

}
