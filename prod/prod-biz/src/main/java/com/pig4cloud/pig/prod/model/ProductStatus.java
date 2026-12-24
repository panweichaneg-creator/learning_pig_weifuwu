package com.pig4cloud.pig.prod.model;

/**
 * 商品状态机：DRAFT(草稿) → PUBLISHED(已上架) → OFF_SHELF(已下架)。
 * 非法流转由 ProductService 抛 BusinessException。
 */
public enum ProductStatus {

	DRAFT("草稿"),

	PUBLISHED("已上架"),

	OFF_SHELF("已下架");

	private final String label;

	ProductStatus(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}