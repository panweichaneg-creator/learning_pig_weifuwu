package com.pig4cloud.pig.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * MEMBER 会员服务客户端：下单前读会员等级（演示加积分链路）。
 * url 为空时按服务名 member-biz 走发现；配置了 member-biz.url（如 http://127.0.0.1:8090）则直连。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
@FeignClient(contextId = "remoteMemberService", name = "member-biz", url = "${member-biz.url:}")
public interface RemoteMemberService {

	/** MEMBER 档案接口返回裸 JSON（字段与 member-biz 的 Member 一致：memberId/level/points...）。 */
	@GetMapping("/member/profiles")
	Map<String, Object> getProfileByUserId(@RequestParam("userId") long userId);

}