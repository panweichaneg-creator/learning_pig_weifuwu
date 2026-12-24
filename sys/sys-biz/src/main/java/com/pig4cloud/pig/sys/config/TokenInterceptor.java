package com.pig4cloud.pig.sys.config;

import com.pig4cloud.pig.sys.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 简单 Token 拦截器：除 /sys/auth/**、/sys/health、swagger 外，
 * 要求 Authorization: Bearer <token>（或裸 token）且 token 有效，否则返回 401。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SYS/BI 子系统需求说明
@Component
public class TokenInterceptor implements HandlerInterceptor {

	private final AuthService authService;

	public TokenInterceptor(AuthService authService) {
		this.authService = authService;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		String token = resolveToken(request);
		try {
			authService.getUserByToken(token);
			return true;
		}
		catch (IllegalArgumentException e) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json;charset=UTF-8");
			response.getWriter().write("{\"code\":401,\"message\":\"未登录或 token 无效\"}");
			return false;
		}
	}

	/** 支持 "Bearer xxx" 与裸 token 两种写法。 */
	static String resolveToken(HttpServletRequest request) {
		String header = request.getHeader("Authorization");
		if (header == null || header.isBlank()) {
			return null;
		}
		if (header.regionMatches(true, 0, "Bearer ", 0, 7)) {
			return header.substring(7).trim();
		}
		return header.trim();
	}

}