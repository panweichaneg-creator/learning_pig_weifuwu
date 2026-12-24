package com.pig4cloud.pig.sys.api;

import com.pig4cloud.pig.sys.model.LoginRequest;
import com.pig4cloud.pig.sys.model.LoginResult;
import com.pig4cloud.pig.sys.model.User;
import com.pig4cloud.pig.sys.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：注册/登录/登出。位于 /sys/auth/**，TokenInterceptor 放行。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SYS/BI 子系统需求说明
@RestController
@RequestMapping("/sys/auth")
@Tag(name = "SYS 认证", description = "用户注册、登录与登出")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	@Operation(summary = "用户注册（用户名唯一，默认 MEMBER 角色）")
	public User register(@Valid @RequestBody LoginRequest request) {
		return authService.register(request);
	}

	@PostMapping("/login")
	@Operation(summary = "用户登录，返回 token 与用户信息")
	public LoginResult login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}

	@PostMapping("/logout")
	@Operation(summary = "登出（作废 Authorization 中的 token）")
	public String logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
		authService.logout(TokenHeaders.resolve(authorization));
		return "ok";
	}

}