package com.pig4cloud.pig.store.model;

import jakarta.validation.constraints.NotNull;

/**
 * 库存调整请求体：delta 为增量（正数入库、负数出库），调整后数量不允许为负。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
public record AdjustStockRequest(@NotNull Long storeId, @NotNull Long skuId, @NotNull Long delta) {

}
