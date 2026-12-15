package com.pig4cloud.pig.product.entity;

import com.pig4cloud.pig.product.enums.AttributeInputType;
import com.pig4cloud.pig.product.enums.AttributeType;
import com.pig4cloud.pig.product.enums.EnableStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "pms_attribute")
public class Attribute {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 64)
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private AttributeType type;

	@Enumerated(EnumType.STRING)
	@Column(name = "input_type", nullable = false, length = 20)
	private AttributeInputType inputType = AttributeInputType.TEXT;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EnableStatus status = EnableStatus.ENABLED;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	public void prePersist() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}
}
