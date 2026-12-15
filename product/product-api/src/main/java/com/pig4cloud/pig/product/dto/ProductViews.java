package com.pig4cloud.pig.product.dto;

import com.pig4cloud.pig.product.enums.AttributeInputType;
import com.pig4cloud.pig.product.enums.AttributeType;
import com.pig4cloud.pig.product.enums.EnableStatus;
import com.pig4cloud.pig.product.enums.SkuStatus;
import com.pig4cloud.pig.product.enums.SpuStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class ProductViews {

	private ProductViews() {
	}

	public record CategoryNode(Long id, Long parentId, String name, Integer level, Integer sort,
			EnableStatus status, List<CategoryNode> children) {
	}

	public record AttributeValueView(Long id, String value, Integer sort) {
	}

	public record AttributeView(Long id, String name, AttributeType type, AttributeInputType inputType,
			EnableStatus status, List<AttributeValueView> values) {
	}

	public record SpuAttributeView(Long attributeId, String attributeName, String customValue,
			List<AttributeValueView> values) {
	}

	public record SkuSpecView(Long attributeId, String attributeName, Long valueId, String value) {
	}

	public record SkuView(Long id, String skuCode, String specJson, String image, BigDecimal salePrice,
			BigDecimal marketPrice, BigDecimal weight, String barcode, SkuStatus status, List<SkuSpecView> specs) {
	}

	public record SpuListView(Long id, String spuCode, String name, Long categoryId, Long brandId,
			String mainImage, SpuStatus status, BigDecimal priceMin, BigDecimal priceMax,
			LocalDateTime createdAt) {
	}

	public record SpuDetailView(Long id, String spuCode, String name, Long categoryId, Long brandId,
			String mainImage, String description, SpuStatus status, BigDecimal priceMin, BigDecimal priceMax,
			List<String> bannerImages, List<SpuAttributeView> attributes, List<SkuView> skus) {
	}

	public record PageResult<T>(int page, int size, long total, int totalPages, List<T> records) {
	}
}
