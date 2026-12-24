package com.pig4cloud.pig.scm.model;

import java.time.Instant;

/**
 * 采购单：poNo 唯一（PO+yyyyMMdd+4位流水），totalAmount 由明细汇总得出。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
public record PurchaseOrder(long id, String poNo, long supplierId, PurchaseOrderStatus status, long totalAmount,
		Instant createdAt) {

	public PurchaseOrder withStatus(PurchaseOrderStatus newStatus) {
		return new PurchaseOrder(id, poNo, supplierId, newStatus, totalAmount, createdAt);
	}

}
