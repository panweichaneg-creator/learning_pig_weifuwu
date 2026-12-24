package com.pig4cloud.pig.sys.service;

import com.pig4cloud.pig.sys.model.LoginRequest;
import com.pig4cloud.pig.sys.model.LoginResult;
import com.pig4cloud.pig.sys.model.User;
import com.pig4cloud.pig.sys.model.UserRole;
import com.pig4cloud.pig.sys.model.UserStatus;
import com.pig4cloud.pig.sys.repository.InMemorySysRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 认证服务：注册、登录（SHA-256 密码校验）、登出、Token 查询。
 * Token 为 UUID，token→userId 映射保存在内存 Map（课程演示版，非真实 JWT）。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SYS/BI 子系统需求说明
@Service
public class AuthService {

	private final InMemorySysRepository repository;

	/** token → userId 的内存会话表。 */
	private final Map<String, Long> tokenStore = new ConcurrentHashMap<>();

	public AuthService(InMemorySysRepository repository) {
		this.repository = repository;
	}

	/** 注册：用户名重复抛 IllegalArgumentException，新注册用户默认为 MEMBER 角色。 */
	public User register(LoginRequest request) {
		if (repository.findByUsername(request.getUsername()).isPresent()) {
			throw new IllegalArgumentException("用户名已存在: " + request.getUsername());
		}
		return repository.save(request.getUsername(), InMemorySysRepository.sha256(request.getPassword()),
				request.getUsername(), UserRole.MEMBER);
	}

	/** 登录：校验密码 → 签发 token。用户不存在/密码错误/被禁用均抛 IllegalArgumentException。 */
	public LoginResult login(LoginRequest request) {
		User user = repository.findByUsername(request.getUsername())
				.orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));
		if (!user.getPasswordHash().equals(InMemorySysRepository.sha256(request.getPassword()))) {
			throw new IllegalArgumentException("用户名或密码错误");
		}
		if (user.getStatus() == UserStatus.DISABLED) {
			throw new IllegalArgumentException("用户已被禁用: " + user.getUsername());
		}
		String token = UUID.randomUUID().toString();
		tokenStore.put(token, user.getId());
		return new LoginResult(token, user.getId(), user.getUsername(), user.getNickname(), user.getRole());
	}

	/** 登出：作废 token；token 不存在时静默忽略（幂等）。 */
	public void logout(String token) {
		if (token != null) {
			tokenStore.remove(token);
		}
	}

	/** 供其他服务鉴权：token 有效返回用户，否则抛 IllegalArgumentException。 */
	public User getUserByToken(String token) {
		Long userId = token == null ? null : tokenStore.get(token);
		if (userId == null) {
			throw new IllegalArgumentException("无效或已过期的 token");
		}
		return repository.findById(userId).orElseThrow(() -> new IllegalArgumentException("token 对应用户不存在"));
	}

}