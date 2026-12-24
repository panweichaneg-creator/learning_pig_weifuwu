package com.pig4cloud.pig.sys.service;

import com.pig4cloud.pig.sys.model.PageResult;
import com.pig4cloud.pig.sys.model.User;
import com.pig4cloud.pig.sys.model.UserStatus;
import com.pig4cloud.pig.sys.repository.InMemorySysRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户管理服务：分页+关键字查询、启用/禁用、修改昵称。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SYS/BI 子系统需求说明
@Service
public class UserService {

	private final InMemorySysRepository repository;

	public UserService(InMemorySysRepository repository) {
		this.repository = repository;
	}

	public User getUser(long id) {
		return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("用户不存在: " + id));
	}

	public List<User> listUsers() {
		return repository.findAll();
	}

	/** 关键字（用户名/昵称）+ 分页查询，page 从 1 开始。 */
	public PageResult<User> searchUsers(String keyword, int page, int size) {
		if (page < 1) {
			page = 1;
		}
		if (size < 1 || size > 100) {
			size = 10;
		}
		List<User> records = repository.search(keyword, page, size);
		return new PageResult<>(records, repository.count(keyword), page, size);
	}

	public User updateStatus(long id, boolean active) {
		return repository.updateStatus(id, active ? UserStatus.ACTIVE : UserStatus.DISABLED);
	}

	public User updateNickname(long id, String nickname) {
		if (nickname == null || nickname.isBlank()) {
			throw new IllegalArgumentException("昵称不能为空");
		}
		return repository.updateNickname(id, nickname);
	}

}