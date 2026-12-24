package com.pig4cloud.pig.member.model;

import java.time.Instant;

/**
 * 积分流水：change 为正表示加分、为负表示扣分，reason 记录业务原因（下单赠分/兑换等）。
 */
public record PointRecord(long id, String memberId, long change, String reason, Instant createdAt) {

}