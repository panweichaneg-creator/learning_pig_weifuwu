package com.pig4cloud.pig.prod.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * 新增商品请求体：名称 2-100 字符，SPU + 多 SKU 批量保存。
 */
public record CreateProductRequest(@NotBlank @Size(min = 2, max = 100) String name, Long categoryId,
		@NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal price,
		@Valid List<SkuItem> skus) {

	/** SKU 条目：skuCode 可空（为空由服务生成），spec 为规格描述。 */
	public record SkuItem(@Size(max = 64) String skuCode, @NotBlank @Size(max = 100) String spec, BigDecimal price) {
	}

}