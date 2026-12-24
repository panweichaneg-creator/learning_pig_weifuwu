package com.pig4cloud.pig.prod.model;

import java.math.BigDecimal;

/**
 * 商品 SKU：SPU 下的规格单元（如颜色/尺码），version 字段为乐观锁预留，
 * 演示版由仓储 synchronized 串行化更新。
 */
public record ProductSku(long id, long productId, String skuCode, String spec, BigDecimal price, long version) {

}