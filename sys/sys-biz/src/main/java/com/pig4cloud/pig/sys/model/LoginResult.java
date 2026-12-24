package com.pig4cloud.pig.sys.model;

/** 登录成功结果：token + 用户基本信息。 */
public class LoginResult {

	private final String token;

	private final long userId;

	private final String username;

	private final String nickname;

	private final UserRole role;

	public LoginResult(String token, long userId, String username, String nickname, UserRole role) {
		this.token = token;
		this.userId = userId;
		this.username = username;
		this.nickname = nickname;
		this.role = role;
	}

	public String getToken() {
		return token;
	}

	public long getUserId() {
		return userId;
	}

	public String getUsername() {
		return username;
	}

	public String getNickname() {
		return nickname;
	}

	public UserRole getRole() {
		return role;
	}

}