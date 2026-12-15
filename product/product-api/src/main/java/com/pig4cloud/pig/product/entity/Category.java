package com.pig4cloud.pig.product.entity;

import com.pig4cloud.pig.product.enums.EnableStatus;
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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "pms_category", indexes = @Index(name = "idx_category_parent", columnList = "parent_id"),
		uniqueConstraints = @UniqueConstraint(name = "uk_category_parent_name", columnNames = { "parent_id",
				"name" }))
public class Category {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "parent_id", nullable = false)
	private Long parentId = 0L;

	@Column(nullable = false, length = 64)
	private String name;

	@Column(nullable = false)
	private Integer level = 1;

	@Column(name = "sort", nullable = false)
	private Integer sort = 0;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EnableStatus status = EnableStatus.ENABLED;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@PrePersist
	public void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		if (createdAt == null) {
			createdAt = now;
		}
		if (updatedAt == null) {
			updatedAt = now;
		}
	}

	@PreUpdate
	public void preUpdate() {
		updatedAt = LocalDateTime.now();
	}
}
