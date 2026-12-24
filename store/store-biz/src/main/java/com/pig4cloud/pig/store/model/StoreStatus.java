package com.pig4cloud.pig.store.model;

/**
 * 门店营业状态：OPEN 营业中 / CLOSED 停业。
 * 停业门店不能再执行"停业"操作（服务层校验），也不能记录交接班。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
public enum StoreStatus {

	/** 营业中 */
	OPEN,

	/** 停业（装修/盘点等） */
	CLOSED

}
