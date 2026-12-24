package com.pig4cloud.pig.sys.api;

import com.pig4cloud.pig.sys.model.PageResult;
import com.pig4cloud.pig.sys.model.User;
import com.pig4cloud.pig.sys.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 用户管理接口：查询/分页/启禁用/改昵称。除按 ID 查询（供其他服务鉴权回查）外，
 * 均受 TokenInterceptor 保护，需要有效 Authorization 头。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SYS/BI 子系统需求说明
@RestController
@RequestMapping("/sys/users")
@Tag(name = "SYS 用户管理", description = "用户查询、分页检索与状态维护（需 Token）")
public class SysController {

	private final UserService userService;

	public SysController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/{id}")
	@Operation(summary = "按 ID 查询用户（供 BI 等其他服务回查，不走拦截器白名单但通常带 token）")
	public User getUser(@PathVariable long id) {
		return userService.getUser(id);
	}

	@GetMapping
	@Operation(summary = "分页+关键字查询用户；不传 keyword 时返回全部当前页")
	public PageResult<User> listUsers(@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
		return userService.searchUsers(keyword, page, size);
	}

	@PutMapping("/{id}/status")
	@Operation(summary = "启用/禁用用户，body: {\"active\": false}")
	public User updateStatus(@PathVariable long id, @RequestBody Map<String, Boolean> body) {
		Boolean active = body.get("active");
		return userService.updateStatus(id, Boolean.TRUE.equals(active));
	}

	@PutMapping("/{id}/nickname")
	@Operation(summary = "修改用户昵称，body: {\"nickname\": \"新昵称\"}")
	public User updateNickname(@PathVariable long id, @RequestBody Map<String, String> body) {
		return userService.updateNickname(id, body.get("nickname"));
	}

}