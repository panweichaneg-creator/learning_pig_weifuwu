package com.pig4cloud.pig.prod.service;

import com.pig4cloud.pig.prod.model.BusinessException;
import com.pig4cloud.pig.prod.model.Category;
import com.pig4cloud.pig.prod.repository.InMemoryProdRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类服务：三级分类树的 CRUD 与按父 ID 查子分类。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 PROD/INV 子系统需求说明
@Service
public class CategoryService {

	/** 分类树最大层级：一级 → 二级 → 三级。 */
	private static final int MAX_LEVEL = 3;

	private final InMemoryProdRepository repository;

	public CategoryService(InMemoryProdRepository repository) {
		this.repository = repository;
	}

	public Category createCategory(String name, long parentId) {
		String trimmed = name == null ? "" : name.trim();
		if (trimmed.isEmpty()) {
			throw new BusinessException("分类名称不能为空");
		}
		if (parentId != 0 && repository.findCategory(parentId).isEmpty()) {
			throw new BusinessException("父分类不存在: " + parentId);
		}
		if (levelOf(parentId) >= MAX_LEVEL) {
			throw new BusinessException("分类最多三级，不能在子分类下再挂子分类");
		}
		if (repository.existsCategoryName(parentId, trimmed)) {
			throw new BusinessException("同级下已存在同名分类: " + trimmed);
		}
		return repository.saveCategory(new Category(repository.nextCategoryId(), trimmed, parentId));
	}

	public List<Category> listCategories() {
		return repository.findAllCategories();
	}

	public List<Category> listChildren(long parentId) {
		return repository.findChildren(parentId);
	}

	/** 组装三级分类树：根列表 + children 嵌套。 */
	public List<Map<String, Object>> categoryTree() {
		List<Map<String, Object>> roots = new ArrayList<>();
		for (Category root : repository.findChildren(0)) {
			Map<String, Object> node = new LinkedHashMap<>();
			node.put("id", root.id());
			node.put("name", root.name());
			node.put("children", childrenNodes(root.id()));
			roots.add(node);
		}
		return roots;
	}

	private List<Map<String, Object>> childrenNodes(long parentId) {
		List<Map<String, Object>> nodes = new ArrayList<>();
		for (Category child : repository.findChildren(parentId)) {
			Map<String, Object> node = new LinkedHashMap<>();
			node.put("id", child.id());
			node.put("name", child.name());
			nodes.add(node);
		}
		return nodes;
	}

	public Category renameCategory(long id, String name) {
		Category category = repository.findCategory(id)
				.orElseThrow(() -> new BusinessException("分类不存在: " + id));
		String trimmed = name == null ? "" : name.trim();
		if (trimmed.isEmpty()) {
			throw new BusinessException("分类名称不能为空");
		}
		if (repository.existsCategoryName(category.parentId(), trimmed)) {
			throw new BusinessException("同级下已存在同名分类: " + trimmed);
		}
		return repository.saveCategory(new Category(id, trimmed, category.parentId()));
	}

	public void deleteCategory(long id) {
		Category category = repository.findCategory(id)
				.orElseThrow(() -> new BusinessException("分类不存在: " + id));
		if (!repository.findChildren(id).isEmpty()) {
			throw new BusinessException("存在子分类，不能删除: " + id);
		}
		repository.deleteCategory(id);
	}

	/** 计算父分类所处层级：parentId=0（挂根）返回 1；否则返回父分类自身层级。 */
	private int levelOf(long parentId) {
		if (parentId == 0) {
			return 1;
		}
		Category parent = repository.findCategory(parentId)
				.orElseThrow(() -> new BusinessException("父分类不存在: " + parentId));
		int level = 1;
		long cursor = parent.parentId();
		while (cursor != 0) {
			final long current = cursor;
			Category ancestor = repository.findCategory(current)
					.orElseThrow(() -> new BusinessException("父分类链断裂: " + current));
			level++;
			cursor = ancestor.parentId();
		}
		return level;
	}

}