package com.pig4cloud.pig.member.model;

import java.time.Instant;

/**
 * 会员档案：memberId 全组唯一（如 "M0001"），userId 关联 SYS 账号。
 * points 当前积分，totalSpent 累计消费金额，等级按累计消费自动升级。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
public record Member(long id, String memberId, long userId, MemberLevel level, long points, long totalSpent,
		Instant registeredAt) {

}