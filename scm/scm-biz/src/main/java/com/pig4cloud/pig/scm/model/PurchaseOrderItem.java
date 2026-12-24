package com.pig4cloud.pig.scm.model;

/**
 * 采购单明细行：skuId/productName 与 PROD 商品主数据对齐（跨组契约）。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
public record PurchaseOrderItem(long id, long poId, long skuId, String productName, int quantity, long unitPrice) {

}
