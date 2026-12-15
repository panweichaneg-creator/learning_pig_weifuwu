package com.pig4cloud.pig.product.entity;

import com.pig4cloud.pig.product.enums.SkuStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "pms_sku", indexes = @Index(name = "idx_sku_spu", columnList = "spu_id"))
public class Sku {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "spu_id", nullable = false)
	private Long spuId;

	@Column(name = "sku_code", nullable = false, unique = true, length = 64)
	private String skuCode;

	@Column(name = "spec_json", columnDefinition = "JSON")
	private String specJson;

	@Column(length = 512)
	private String image;

	@Column(name = "sale_price", nullable = false, precision = 10, scale = 2)
	private BigDecimal salePrice;

	@Column(name = "cost_price", precision = 10, scale = 2)
	private BigDecimal costPrice;

	@Column(name = "market_price", precision = 10, scale = 2)
	private BigDecimal marketPrice;

	@Column(precision = 10, scale = 3)
	private BigDecimal weight;

	@Column(length = 64)
	private String barcode;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private SkuStatus status = SkuStatus.ENABLED;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@Column(nullable = false)
	private Integer deleted = 0;

	@PrePersist
	public void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		if (createdAt == null) {
			createdAt = now;
		}
		if (updatedAt == null) {
			updatedAt = now;
		}
		if (deleted == null) {
			deleted = 0;
		}
	}

	@PreUpdate
	public void preUpdate() {
		updatedAt = LocalDateTime.now();
	}
}
