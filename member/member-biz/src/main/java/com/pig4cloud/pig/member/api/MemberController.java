package com.pig4cloud.pig.member.api;

import com.pig4cloud.pig.member.model.CreateMemberRequest;
import com.pig4cloud.pig.member.model.Member;
import com.pig4cloud.pig.member.model.PointChangeRequest;
import com.pig4cloud.pig.member.model.PointRecord;
import com.pig4cloud.pig.member.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 会员管理 REST 接口：档案查询/建档、等级升级、积分加减与流水。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
@RestController
@RequestMapping("/member")
@Tag(name = "会员管理", description = "会员档案、等级升级、积分流水")
public class MemberController {

	private final MemberService memberService;

	public MemberController(MemberService memberService) {
		this.memberService = memberService;
	}

	@GetMapping("/profiles")
	@Operation(summary = "按 userId 查会员档案，不存在自动注册普通会员（ORDER 下单前读等级用）")
	public Member getProfileByUserId(@RequestParam long userId) {
		return memberService.getOrRegister(userId);
	}

	@PostMapping("/profiles")
	@Operation(summary = "手动建档：初始 NORMAL、0 积分")
	public Member createProfile(@Valid @RequestBody CreateMemberRequest request) {
		return memberService.register(request.userId());
	}

	@GetMapping("/profiles/{id}")
	@Operation(summary = "按主键 id 查会员详情")
	public Member getProfile(@PathVariable long id) {
		return memberService.getById(id);
	}

	@PutMapping("/profiles/{memberId}/level")
	@Operation(summary = "升级等级：按累计消费重新计算，只升不降")
	public Member upgradeLevel(@PathVariable String memberId) {
		return memberService.upgradeLevel(memberId);
	}

	@PostMapping("/points/add")
	@Operation(summary = "加积分并记流水（下单赠分等）")
	public PointRecord addPoints(@Valid @RequestBody PointChangeRequest request) {
		return memberService.addPoints(request.memberId(), request.points(), request.reason());
	}

	@PostMapping("/points/deduct")
	@Operation(summary = "扣积分并记流水，余额不足报错")
	public PointRecord deductPoints(@Valid @RequestBody PointChangeRequest request) {
		return memberService.deductPoints(request.memberId(), request.points(), request.reason());
	}

	@GetMapping("/points/records")
	@Operation(summary = "查询会员积分流水")
	public List<PointRecord> pointRecords(@RequestParam String memberId) {
		return memberService.listPointRecords(memberId);
	}

	@GetMapping("/profiles/page")
	@Operation(summary = "分页查询会员列表（演示用）")
	public List<Member> listProfiles(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return memberService.list(page, size);
	}

	@GetMapping("/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}

}