package com.pig4cloud.pig.product.enums;

import lombok.Getter;

@Getter
public enum ImageType {
	MAIN("主图"),
	BANNER("轮播图"),
	DETAIL("详情图");

	private final String desc;

	ImageType(String desc) {
		this.desc = desc;
	}

	public static ImageType of(String name) {
		for (ImageType type : values()) {
			if (type.name().equalsIgnoreCase(name)) {
				return type;
			}
		}
		throw new IllegalArgumentException("未知的图片类型: " + name);
	}
}
