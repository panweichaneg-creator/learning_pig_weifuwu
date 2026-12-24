package com.pig4cloud.pig.member.service;

import com.pig4cloud.pig.member.model.Member;
import com.pig4cloud.pig.member.model.MemberLevel;
import com.pig4cloud.pig.member.model.PointRecord;
import com.pig4cloud.pig.member.repository.InMemoryMemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MEMBER 单元测试：不启动 Spring 上下文，直接 new service + repository。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
class MemberServiceTest {

	private InMemoryMemberRepository repository;

	private MemberService service;

	@BeforeEach
	void setUp() {
		repository = new InMemoryMemberRepository();
		service = new MemberService(repository);
	}

	@Test
	void autoRegistersNormalMemberWhenUserIdUnknown() {
		Member member = service.getOrRegister(100L);
		assertEquals(MemberLevel.NORMAL, member.level());
		assertEquals(0, member.points());
		assertTrue(member.memberId().startsWith("M"));

		// 再查一次应返回同一档案，不重复建档
		Member again = service.getOrRegister(100L);
		assertEquals(member.id(), again.id());
	}

	@Test
	void levelUpgradeThresholdBoundaries() {
		Member member = service.getOrRegister(200L);

		// 999 → 仍为 NORMAL（阈值边界之下）
		service.addSpent(member.memberId(), 999);
		assertEquals(MemberLevel.NORMAL, service.getByMemberId(member.memberId()).level());

		// +1 → 恰好 1000 → SILVER（阈值边界）
		service.addSpent(member.memberId(), 1);
		assertEquals(MemberLevel.SILVER, service.getByMemberId(member.memberId()).level());

		// 累计到 5000 → GOLD；20000 → PLATINUM
		service.addSpent(member.memberId(), 4000);
		assertEquals(MemberLevel.GOLD, service.getByMemberId(member.memberId()).level());
		service.addSpent(member.memberId(), 15000);
		assertEquals(MemberLevel.PLATINUM, service.getByMemberId(member.memberId()).level());
	}

	@Test
	void deductPointsRejectsInsufficientBalance() {
		Member member = service.getOrRegister(300L); // 0 积分
		assertThrows(BusinessException.class, () -> service.deductPoints(member.memberId(), 10, "兑换"));
		assertEquals(0, service.getByMemberId(member.memberId()).points());

		service.addPoints(member.memberId(), 50, "注册礼");
		assertThrows(BusinessException.class, () -> service.deductPoints(member.memberId(), 51, "兑换大额"));
		assertEquals(50, service.getByMemberId(member.memberId()).points());
	}

	@Test
	void pointRecordsTrackEveryChange() {
		Member member = service.getOrRegister(400L);
		service.addPoints(member.memberId(), 100, "下单赠分");
		service.deductPoints(member.memberId(), 30, "积分兑换");

		assertEquals(2, service.listPointRecords(member.memberId()).size());
		PointRecord first = service.listPointRecords(member.memberId()).get(0);
		assertEquals(100, first.change());
		assertEquals("下单赠分", first.reason());
	}

	@Test
	void manualRegisterRejectsDuplicateUserId() {
		service.register(500L);
		assertThrows(BusinessException.class, () -> service.register(500L));
	}

}