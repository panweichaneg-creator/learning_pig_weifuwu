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
@Table(name = "pms_sku_spec",
		indexes = {
				@Index(name = "idx_sku_spec_sku", columnList = "sku_id"),
				@Index(name = "idx_sku_spec_attr", columnList = "attribute_id")
		},
		uniqueConstraints = @UniqueConstraint(name = "uk_sku_spec", columnNames = {"sku_id", "attribute_id"}))
public class SkuSpec {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "sku_id", nullable = false)
	private Long skuId;

	@Column(name = "attribute_id", nullable = false)
	private Long attributeId;

	@Column(name = "value_id", nullable = false)
	private Long valueId;
}
