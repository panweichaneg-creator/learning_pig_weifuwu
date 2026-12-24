package com.pig4cloud.pig.scm.model;

import java.time.Instant;

/**
 * 收货验收记录：PO 从 APPROVED → RECEIVED 时生成，operator 为验收人。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
public record ReceiptRecord(long id, long poId, Instant receivedAt, String operator) {

}
