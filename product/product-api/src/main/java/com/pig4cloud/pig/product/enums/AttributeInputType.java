package com.pig4cloud.pig.product.enums;

import lombok.Getter;

@Getter
public enum AttributeInputType {
	TEXT("文本输入"),
	SINGLE("单选"),
	MULTI("多选");

	private final String desc;

	AttributeInputType(String desc) {
		this.desc = desc;
	}

	public static AttributeInputType of(String name) {
		for (AttributeInputType type : values()) {
			if (type.name().equalsIgnoreCase(name)) {
				return type;
			}
		}
		throw new IllegalArgumentException("未知的录入方式: " + name);
	}
}
