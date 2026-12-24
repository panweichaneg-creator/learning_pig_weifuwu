package com.pig4cloud.pig.sys.model;

import java.time.Instant;

/**
 * 用户实体。password 存放 SHA-256 十六进制哈希，不存明文。
 */
public class User {

	private final long id;

	private final String username;

	private final String passwordHash;

	private volatile String nickname;

	private final UserRole role;

	private volatile UserStatus status;

	private final Instant createdAt;

	public User(long id, String username, String passwordHash, String nickname, UserRole role, UserStatus status,
			Instant createdAt) {
		this.id = id;
		this.username = username;
		this.passwordHash = passwordHash;
		this.nickname = nickname;
		this.role = role;
		this.status = status;
		this.createdAt = createdAt;
	}

	public long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public UserRole getRole() {
		return role;
	}

	public UserStatus getStatus() {
		return status;
	}

	public void setStatus(UserStatus status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}