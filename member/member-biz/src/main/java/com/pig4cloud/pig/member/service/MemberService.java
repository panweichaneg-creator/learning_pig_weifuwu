package com.pig4cloud.pig.member.service;

import com.pig4cloud.pig.member.model.Member;
import com.pig4cloud.pig.member.model.MemberLevel;
import com.pig4cloud.pig.member.model.PointRecord;
import com.pig4cloud.pig.member.repository.InMemoryMemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 会员核心服务：自动注册、等级升级（按累计消费阈值）、积分加减与流水。
 * 等级阈值：SILVER ≥ 1000，GOLD ≥ 5000，PLATINUM ≥ 20000；只升不降。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
@Service
public class MemberService {

	private static final long SILVER_THRESHOLD = 1000;

	private static final long GOLD_THRESHOLD = 5000;

	private static final long PLATINUM_THRESHOLD = 20000;

	private final InMemoryMemberRepository repository;

	public MemberService(InMemoryMemberRepository repository) {
		this.repository = repository;
	}

	/** 按 userId 查会员；不存在则自动注册一个普通会员（懒建档）。 */
	public Member getOrRegister(long userId) {
		return repository.findByUserId(userId).orElseGet(() -> repository.insert(userId));
	}

	public Member getById(long id) {
		return repository.findById(id).orElseThrow(() -> new BusinessException("会员不存在: " + id));
	}

	public Member getByMemberId(String memberId) {
		return repository.findByMemberId(memberId).orElseThrow(() -> new BusinessException("会员不存在: " + memberId));
	}

	public List<Member> list(int page, int size) {
		return repository.findAll(page, size);
	}

	/** 手动建档：初始 NORMAL、0 积分。 */
	public Member register(long userId) {
		repository.findByUserId(userId).ifPresent(existing -> {
			throw new BusinessException("该用户已有会员档案: userId=" + userId);
		});
		return repository.insert(userId);
	}

	/** 累计消费入账并尝试升级等级；返回升级后的会员。 */
	public Member addSpent(String memberId, long amount) {
		if (amount < 0) {
			throw new BusinessException("累计消费金额不能为负: " + amount);
		}
		Member member = getByMemberId(memberId);
		Member updated = repository.update(
				new Member(member.id(), member.memberId(), member.userId(), resolveLevel(member.totalSpent() + amount),
						member.points(), member.totalSpent() + amount, member.registeredAt()));
		return updated;
	}

	/** 升级等级：按累计消费重新计算目标等级，只升不降。 */
	public Member upgradeLevel(String memberId) {
		Member member = getByMemberId(memberId);
		MemberLevel target = resolveLevel(member.totalSpent());
		if (target.ordinal() <= member.level().ordinal()) {
			return member;
		}
		return repository.update(
				new Member(member.id(), member.memberId(), member.userId(), target, member.points(), member.totalSpent(),
						member.registeredAt()));
	}

	/** 加积分并记录流水。 */
	public PointRecord addPoints(String memberId, long points, String reason) {
		if (points <= 0) {
			throw new BusinessException("积分变动值必须为正数: " + points);
		}
		Member member = getByMemberId(memberId);
		repository.update(new Member(member.id(), member.memberId(), member.userId(), member.level(),
				member.points() + points, member.totalSpent(), member.registeredAt()));
		return repository.insertPointRecord(memberId, points, blankToDefault(reason, "加分"));
	}

	/** 扣积分并记录流水；余额不足抛 BusinessException。 */
	public PointRecord deductPoints(String memberId, long points, String reason) {
		if (points <= 0) {
			throw new BusinessException("积分变动值必须为正数: " + points);
		}
		Member member = getByMemberId(memberId);
		if (member.points() < points) {
			throw new BusinessException(
					"积分不足，无法扣减: 当前=" + member.points() + ", 需扣=" + points);
		}
		repository.update(new Member(member.id(), member.memberId(), member.userId(), member.level(),
				member.points() - points, member.totalSpent(), member.registeredAt()));
		return repository.insertPointRecord(memberId, -points, blankToDefault(reason, "扣分"));
	}

	public List<PointRecord> listPointRecords(String memberId) {
		getByMemberId(memberId);
		return repository.findPointRecordsByMemberId(memberId);
	}

	/** 可选依赖探测：ORDER 通过 Feign 调 MEMBER 时复用此逻辑（读档案不建档）。 */
	public Optional<Member> findOptional(long userId) {
		return repository.findByUserId(userId);
	}

	private static MemberLevel resolveLevel(long totalSpent) {
		if (totalSpent >= PLATINUM_THRESHOLD) {
			return MemberLevel.PLATINUM;
		}
		if (totalSpent >= GOLD_THRESHOLD) {
			return MemberLevel.GOLD;
		}
		if (totalSpent >= SILVER_THRESHOLD) {
			return MemberLevel.SILVER;
		}
		return MemberLevel.NORMAL;
	}

	private static String blankToDefault(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value;
	}

}