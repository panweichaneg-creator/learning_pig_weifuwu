package com.pig4cloud.pig.prod.model;

import java.time.Instant;
import java.util.List;

/**
 * 商品 SPU：可变对象（非 record），因为状态机会原地修改 status，
 * 且仓储按引用存储以便 update/delete 生效。spuCode 全局唯一，自动生成。
 */
public class Product {

	private final long id;

	private final String spuCode;

	private String name;

	private Long categoryId;

	private ProductStatus status;

	private java.math.BigDecimal price;

	private List<ProductSku> skus;

	private final Instant createdAt;

	public Product(long id, String spuCode, String name, Long categoryId, ProductStatus status,
			java.math.BigDecimal price, List<ProductSku> skus, Instant createdAt) {
		this.id = id;
		this.spuCode = spuCode;
		this.name = name;
		this.categoryId = categoryId;
		this.status = status;
		this.price = price;
		this.skus = skus == null ? List.of() : List.copyOf(skus);
		this.createdAt = createdAt;
	}

	public long getId() {
		return id;
	}

	public String getSpuCode() {
		return spuCode;
	}

	public synchronized String getName() {
		return name;
	}

	public synchronized void setName(String name) {
		this.name = name;
	}

	public synchronized Long getCategoryId() {
		return categoryId;
	}

	public synchronized void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public synchronized ProductStatus getStatus() {
		return status;
	}

	public synchronized void setStatus(ProductStatus status) {
		this.status = status;
	}

	public synchronized java.math.BigDecimal getPrice() {
		return price;
	}

	public synchronized void setPrice(java.math.BigDecimal price) {
		this.price = price;
	}

	public synchronized List<ProductSku> getSkus() {
		return skus;
	}

	public synchronized void setSkus(List<ProductSku> skus) {
		this.skus = skus == null ? List.of() : List.copyOf(skus);
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}