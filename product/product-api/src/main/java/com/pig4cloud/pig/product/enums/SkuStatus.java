package com.pig4cloud.pig.product.enums;

import lombok.Getter;

@Getter
public enum SkuStatus {
	ENABLED("启用"),
	DISABLED("停用");

	private final String desc;

	SkuStatus(String desc) {
		this.desc = desc;
	}

	public static SkuStatus of(String name) {
		for (SkuStatus status : values()) {
			if (status.name().equalsIgnoreCase(name)) {
				return status;
			}
		}
		throw new IllegalArgumentException("未知的 SKU 状态: " + name);
	}
}
