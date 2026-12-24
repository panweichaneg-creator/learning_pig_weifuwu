package com.pig4cloud.pig.store.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * 记录交接班请求体：type 只能是 OPEN_SHIFT / CLOSE_SHIFT，amount 为当班现金（非负）。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
public record RecordShiftRequest(@NotNull ShiftType type, @NotBlank String operator,
		@NotNull @PositiveOrZero Long amount) {

}
