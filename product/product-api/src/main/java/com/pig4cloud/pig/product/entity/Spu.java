package com.pig4cloud.pig.product.entity;

import com.pig4cloud.pig.product.enums.SpuStatus;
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
@Table(name = "pms_spu", indexes = {
		@Index(name = "idx_spu_category", columnList = "category_id"),
		@Index(name = "idx_spu_status", columnList = "status")
})
public class Spu {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "spu_code", nullable = false, unique = true, length = 64)
	private String spuCode;

	@Column(nullable = false, length = 128)
	private String name;

	@Column(name = "category_id", nullable = false)
	private Long categoryId;

	@Column(name = "brand_id")
	private Long brandId;

	@Column(name = "main_image", length = 512)
	private String mainImage;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private SpuStatus status = SpuStatus.DRAFT;

	@Column(name = "price_min", precision = 10, scale = 2)
	private BigDecimal priceMin;

	@Column(name = "price_max", precision = 10, scale = 2)
	private BigDecimal priceMax;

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
