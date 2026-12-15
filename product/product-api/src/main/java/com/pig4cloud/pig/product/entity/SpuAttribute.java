package com.pig4cloud.pig.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "pms_spu_attribute", indexes = @Index(name = "idx_spu_attr_spu", columnList = "spu_id"),
		uniqueConstraints = @UniqueConstraint(name = "uk_spu_attribute", columnNames = { "spu_id", "attribute_id" }))
public class SpuAttribute {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "spu_id", nullable = false)
	private Long spuId;

	@Column(name = "attribute_id", nullable = false)
	private Long attributeId;

	@Column(name = "value_ids", length = 512)
	private String valueIds;

	@Column(name = "custom_value", length = 128)
	private String customValue;
}
