package com.pig4cloud.pig.member.model;

/**
 * 会员等级：普通 / 银卡 / 金卡 / 铂金。累计消费达到阈值自动升级，只升不降。
 */
public enum MemberLevel {

	/** 普通会员（默认） */
	NORMAL("普通会员"),

	/** 银卡会员：累计消费 ≥ 1000 */
	SILVER("银卡会员"),

	/** 金卡会员：累计消费 ≥ 5000 */
	GOLD("金卡会员"),

	/** 铂金会员：累计消费 ≥ 20000 */
	PLATINUM("铂金会员");

	private final String label;

 MemberLevel(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}