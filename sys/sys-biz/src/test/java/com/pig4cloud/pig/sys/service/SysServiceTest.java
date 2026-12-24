package com.pig4cloud.pig.sys.service;

import com.pig4cloud.pig.sys.model.LoginRequest;
import com.pig4cloud.pig.sys.model.LoginResult;
import com.pig4cloud.pig.sys.model.PageResult;
import com.pig4cloud.pig.sys.model.User;
import com.pig4cloud.pig.sys.model.UserStatus;
import com.pig4cloud.pig.sys.repository.InMemorySysRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * SYS 单元测试：不启动 Spring 上下文，直接 new service + repository。
 */
class SysServiceTest {

	private final InMemorySysRepository repository = new InMemorySysRepository();

	private final AuthService authService = new AuthService(repository);

	private final UserService userService = new UserService(repository);

	@Test
	void registerRejectsDuplicateUsername() {
		authService.register(new LoginRequest("newbie", "pass1234"));
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> authService.register(new LoginRequest("newbie", "pass5678")));
		assertTrue(e.getMessage().contains("用户名已存在"));
	}

	@Test
	void registerSeedsAdminAndMemberDemoAccounts() {
		assertEquals(2, userService.listUsers().size());
		assertNotNull(repository.findByUsername("admin").orElseThrow());
		assertNotNull(repository.findByUsername("member1").orElseThrow());
	}

	@Test
	void loginWithWrongPasswordThrows() {
		assertThrows(IllegalArgumentException.class, () -> authService.login(new LoginRequest("admin", "bad-pass")));
		assertThrows(IllegalArgumentException.class, () -> authService.login(new LoginRequest("ghost", "pass1234")));
	}

	@Test
	void loginReturnsTokenAndUserInfo() {
		LoginResult result = authService.login(new LoginRequest("member1", InMemorySysRepository.DEMO_MEMBER_PASSWORD));
		assertNotNull(result.getToken());
		assertEquals("member1", result.getUsername());
		assertEquals(2, result.getUserId());
	}

	@Test
	void getUserByTokenResolvesUserAndRejectsInvalid() {
		LoginResult result = authService.login(new LoginRequest("admin", InMemorySysRepository.DEMO_ADMIN_PASSWORD));
		assertEquals("admin", authService.getUserByToken(result.getToken()).getUsername());
		assertThrows(IllegalArgumentException.class, () -> authService.getUserByToken("no-such-token"));
	}

	@Test
	void logoutInvalidatesToken() {
		LoginResult result = authService.login(new LoginRequest("member1", InMemorySysRepository.DEMO_MEMBER_PASSWORD));
		authService.logout(result.getToken());
		assertThrows(IllegalArgumentException.class, () -> authService.getUserByToken(result.getToken()));
	}

	@Test
	void disabledUserCannotLogin() {
		User member = repository.findByUsername("member1").orElseThrow();
		userService.updateStatus(member.getId(), false);
		assertEquals(UserStatus.DISABLED, member.getStatus());

		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> authService.login(new LoginRequest("member1", InMemorySysRepository.DEMO_MEMBER_PASSWORD)));
		assertTrue(e.getMessage().contains("禁用"));

		// 重新启用后可以登录
		userService.updateStatus(member.getId(), true);
		assertNotNull(authService.login(new LoginRequest("member1", InMemorySysRepository.DEMO_MEMBER_PASSWORD))
				.getToken());
	}

	@Test
	void searchUsersPaginatesAndFiltersByKeyword() {
		for (int i = 2; i <= 5; i++) {
			authService.register(new LoginRequest("user" + i, "pass1234"));
		}
		PageResult<User> page1 = userService.searchUsers(null, 1, 4);
		assertEquals(6, page1.getTotal()); // 预置 admin/member1 + user2..user5
		assertEquals(4, page1.getRecords().size());

		PageResult<User> page2 = userService.searchUsers(null, 2, 4);
		assertEquals(2, page2.getRecords().size());
		assertFalse(page2.getRecords().isEmpty());

		PageResult<User> keywordPage = userService.searchUsers("user3", 1, 10);
		assertEquals(1, keywordPage.getTotal());
		assertEquals("user3", keywordPage.getRecords().getFirst().getUsername());
	}

	@Test
	void updateNicknameRejectsBlank() {
		User member = repository.findByUsername("member1").orElseThrow();
		assertThrows(IllegalArgumentException.class, () -> userService.updateNickname(member.getId(), "  "));
		assertEquals("新昵称", userService.updateNickname(member.getId(), "新昵称").getNickname());
	}

}