package com.pig4cloud.pig.scm.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * 创建采购单请求体：supplierId 必须存在（Feign 可选校验），items 不能为空。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
public record CreatePurchaseOrderRequest(@NotNull Long supplierId, @NotEmpty @Valid List<Item> items) {

	/** 明细行：skuId 与 PROD 商品主数据对齐，unitPrice 为非负整数分。 */
	public record Item(@NotNull Long skuId, String productName, @Positive int quantity, @Positive long unitPrice) {

	}

}
