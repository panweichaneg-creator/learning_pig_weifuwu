package com.pig4cloud.pig.product.enums;

import lombok.Getter;

@Getter
public enum AttributeType {
	PRODUCT("商品属性"),
	SPEC("规格属性");

	private final String desc;

	AttributeType(String desc) {
		this.desc = desc;
	}

	public static AttributeType of(String name) {
		for (AttributeType type : values()) {
			if (type.name().equalsIgnoreCase(name)) {
				return type;
			}
		}
		throw new IllegalArgumentException("未知的属性类型: " + name);
	}
}
