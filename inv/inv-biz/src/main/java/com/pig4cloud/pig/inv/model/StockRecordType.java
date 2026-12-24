package com.pig4cloud.pig.inv.model;

/** 台账流水类型：IN 入库 / OUT 出库 / LOCK 锁定（下单预占）/ UNLOCK 解锁。 */
public enum StockRecordType {

	IN,

	OUT,

	LOCK,

	UNLOCK

}