package com.pig4cloud.pig.product.enums;

import lombok.Getter;

@Getter
public enum SpuStatus {
	DRAFT("草稿"),
	PENDING_REVIEW("待审核"),
	PUBLISHED("已发布"),
	DISABLED("已停用");

	private final String desc;

	SpuStatus(String desc) {
		this.desc = desc;
	}

	public static SpuStatus of(String name) {
		for (SpuStatus status : values()) {
			if (status.name().equalsIgnoreCase(name)) {
				return status;
			}
		}
		throw new IllegalArgumentException("未知的 SPU 状态: " + name);
	}
}
