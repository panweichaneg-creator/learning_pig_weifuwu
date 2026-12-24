package com.pig4cloud.pig.store.model;

/**
 * 门店库存条目：某门店（storeId）中某商品（skuId，来自主数据 PROD）的在库数量。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
public record StoreStockItem(long id, long storeId, long skuId, long quantity) {

}
