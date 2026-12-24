package com.pig4cloud.pig.member.repository;

import com.pig4cloud.pig.member.model.Member;
import com.pig4cloud.pig.member.model.MemberLevel;
import com.pig4cloud.pig.member.model.PointRecord;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存仓储：会员档案与积分流水。演示用，重启即清空；预置几个演示会员便于联调。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
@Repository
public class InMemoryMemberRepository {

	private final AtomicLong memberSeq = new AtomicLong();

	private final AtomicLong pointRecordIdSeq = new AtomicLong();

	private final Map<Long, Member> members = new ConcurrentHashMap<>();

	private final Map<Long, PointRecord> pointRecords = new ConcurrentHashMap<>();

	public InMemoryMemberRepository() {
		insertWithLevel(1L, MemberLevel.NORMAL, 100, 0);
		insertWithLevel(2L, MemberLevel.SILVER, 500, 1500);
		insertWithLevel(3L, MemberLevel.GOLD, 2000, 6000);
	}

	private long nextMemberId() {
		return memberSeq.incrementAndGet();
	}

	private void save(Member member) {
		members.put(member.id(), member);
	}

	public Member insert(long userId, MemberLevel level, long points, long totalSpent) {
		long seq = nextMemberId();
		Member member = new Member(seq, String.format("M%04d", seq), userId, level, points, totalSpent, Instant.now());
		save(member);
		return member;
	}

	public Member insert(long userId) {
		return insert(userId, MemberLevel.NORMAL, 0, 0);
	}

	private Member insertWithLevel(long userId, MemberLevel level, long points, long totalSpent) {
		return insert(userId, level, points, totalSpent);
	}

	public Optional<Member> findById(long id) {
		return Optional.ofNullable(members.get(id));
	}

	public Optional<Member> findByUserId(long userId) {
		return members.values().stream().filter(member -> member.userId() == userId).findFirst();
	}

	public Optional<Member> findByMemberId(String memberId) {
		return members.values().stream().filter(member -> member.memberId().equals(memberId)).findFirst();
	}

	public List<Member> findAll(int page, int size) {
		int safePage = Math.max(page, 0);
		int safeSize = size <= 0 ? 10 : size;
		return members.values().stream().sorted(Comparator.comparingLong(Member::id)).skip((long) safePage * safeSize)
				.limit(safeSize).toList();
	}

	public long count() {
		return members.size();
	}

	public Member update(Member member) {
		members.put(member.id(), member);
		return member;
	}

	public PointRecord insertPointRecord(String memberId, long change, String reason) {
		PointRecord record = new PointRecord(pointRecordIdSeq.incrementAndGet(), memberId, change, reason,
				Instant.now());
		pointRecords.put(record.id(), record);
		return record;
	}

	public List<PointRecord> findPointRecordsByMemberId(String memberId) {
		return pointRecords.values().stream().filter(record -> record.memberId().equals(memberId))
				.sorted(Comparator.comparingLong(PointRecord::id)).toList();
	}

	public long countPointRecords() {
		return pointRecords.size();
	}

}