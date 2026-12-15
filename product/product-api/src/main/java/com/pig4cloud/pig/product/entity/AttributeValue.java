package com.pig4cloud.pig.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "pms_attribute_value", indexes = @Index(name = "idx_attr_value_attr", columnList = "attribute_id"))
public class AttributeValue {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "attribute_id", nullable = false)
	private Long attributeId;

	@Column(nullable = false, length = 128)
	private String value;

	@Column(name = "sort", nullable = false)
	private Integer sort = 0;
}
