package com.pig4cloud.pig.product.enums;

import lombok.Getter;

@Getter
public enum EnableStatus {
	ENABLED("启用"),
	DISABLED("禁用");

	private final String desc;

	EnableStatus(String desc) {
		this.desc = desc;
	}

	public static EnableStatus of(String name) {
		for (EnableStatus status : values()) {
			if (status.name().equalsIgnoreCase(name)) {
				return status;
			}
		}
		throw new IllegalArgumentException("未知的启停用状态: " + name);
	}
}
