package com.pig4cloud.pig.sys.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 注册/登录请求体。 */
public class LoginRequest {

	@NotBlank(message = "用户名不能为空")
	private String username;

	@NotBlank(message = "密码不能为空")
	@Size(min = 6, max = 64, message = "密码长度须在6-64之间")
	private String password;

	public LoginRequest() {
	}

	public LoginRequest(String username, String password) {
		this.username = username;
		this.password = password;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}