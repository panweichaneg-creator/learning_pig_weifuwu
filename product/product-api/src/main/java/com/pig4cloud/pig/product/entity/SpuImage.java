package com.pig4cloud.pig.product.entity;

import com.pig4cloud.pig.product.enums.ImageType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "pms_spu_image", indexes = @Index(name = "idx_spu_image_spu", columnList = "spu_id"))
public class SpuImage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "spu_id", nullable = false)
	private Long spuId;

	@Column(nullable = false, length = 512)
	private String url;

	@Column(name = "sort", nullable = false)
	private Integer sort = 0;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ImageType type = ImageType.BANNER;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	public void prePersist() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}
}
