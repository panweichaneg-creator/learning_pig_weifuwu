package com.pig4cloud.pig.store.model;

import java.time.Instant;

/**
 * 交接班记录：OPEN_SHIFT 开班 / CLOSE_SHIFT 交班（打烊），amount 为当班现金。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
public record ShiftRecord(long id, long storeId, ShiftType type, String operator, long amount, Instant createdAt) {

}
