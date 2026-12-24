package com.pig4cloud.pig.sys.repository;

import com.pig4cloud.pig.sys.model.User;
import com.pig4cloud.pig.sys.model.UserRole;
import com.pig4cloud.pig.sys.model.UserStatus;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存用户仓储：ConcurrentHashMap 存储 + AtomicLong 发号。演示用，重启即清空。
 * 启动时预置 admin / member1 两个演示账号（密码 SHA-256 哈希存储）。
 */
@Repository
public class InMemorySysRepository {

	/** 预置演示账号的明文密码（仅课程演示用）：admin/admin123、member1/member123。 */
	public static final String DEMO_ADMIN_PASSWORD = "admin123";

	public static final String DEMO_MEMBER_PASSWORD = "member123";

	private final AtomicLong idGenerator = new AtomicLong();

	private final ConcurrentHashMap<Long, User> users = new ConcurrentHashMap<>();

	private final ConcurrentHashMap<String, Long> usernameIndex = new ConcurrentHashMap<>();

	public InMemorySysRepository() {
		save("admin", sha256(DEMO_ADMIN_PASSWORD), "系统管理员", UserRole.ADMIN);
		save("member1", sha256(DEMO_MEMBER_PASSWORD), "演示会员", UserRole.MEMBER);
	}

	/** 新建用户；username 重复时抛 IllegalArgumentException。 */
	public User save(String username, String passwordHash, String nickname, UserRole role) {
		Long existing = usernameIndex.putIfAbsent(username, -1L);
		if (existing != null) {
			throw new IllegalArgumentException("用户名已存在: " + username);
		}
		long id = idGenerator.incrementAndGet();
		User user = new User(id, username, passwordHash, nickname, role, UserStatus.ACTIVE, Instant.now());
		users.put(id, user);
		usernameIndex.put(username, id);
		return user;
	}

	public Optional<User> findById(long id) {
		return Optional.ofNullable(users.get(id));
	}

	public Optional<User> findByUsername(String username) {
		Long id = usernameIndex.get(username);
		return id == null ? Optional.empty() : Optional.ofNullable(users.get(id));
	}

	public List<User> findAll() {
		return users.values().stream().sorted(Comparator.comparingLong(User::getId)).toList();
	}

	/** 关键字（用户名/昵称包含匹配）+ 分页查询，按 id 升序。 */
	public List<User> search(String keyword, int page, int size) {
		List<User> filtered = users.values().stream()
				.filter(user -> keyword == null || keyword.isBlank()
						|| user.getUsername().contains(keyword)
						|| (user.getNickname() != null && user.getNickname().contains(keyword)))
				.sorted(Comparator.comparingLong(User::getId)).toList();
		long start = (long) (page - 1) * size;
		int from = start >= filtered.size() ? filtered.size() : (int) start;
		int to = (int) Math.min(start + size, filtered.size());
		return filtered.subList(from, to);
	}

	public long count(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			return users.size();
		}
		return users.values()
				.stream()
				.filter(user -> user.getUsername().contains(keyword)
						|| (user.getNickname() != null && user.getNickname().contains(keyword)))
				.count();
	}

	public User updateStatus(long id, UserStatus status) {
		User user = users.get(id);
		if (user == null) {
			throw new IllegalArgumentException("用户不存在: " + id);
		}
		user.setStatus(status);
		return user;
	}

	public User updateNickname(long id, String nickname) {
		User user = users.get(id);
		if (user == null) {
			throw new IllegalArgumentException("用户不存在: " + id);
		}
		user.setNickname(nickname);
		return user;
	}

	/** SHA-256 十六进制哈希（登录校验与密码存储均走此方法）。 */
	public static String sha256(String raw) {
		try {
			byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
					.digest(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder(digest.length * 2);
			for (byte b : digest) {
				sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
			}
			return sb.toString();
		}
		catch (java.security.NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 不可用", e);
		}
	}

}