package com.pig4cloud.pig.inv.model;

import java.time.Instant;

/** 库存台账流水：每次出入库/锁定解锁追加一条，供审计与 BI 分析。 */
public record StockRecord(long id, long skuId, StockRecordType type, long quantity, String reason, Instant createdAt) {

}