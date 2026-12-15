package com.pig4cloud.pig.product.service.impl;

import com.pig4cloud.pig.product.dto.ProductDtos.CategoryCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.CategoryUpdate;
import com.pig4cloud.pig.product.dto.ProductViews.CategoryNode;
import com.pig4cloud.pig.product.entity.Category;
import com.pig4cloud.pig.product.enums.EnableStatus;
import com.pig4cloud.pig.product.repository.CategoryRepository;
import com.pig4cloud.pig.product.repository.SpuRepository;
import com.pig4cloud.pig.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
//service注解也包含@Component注解，所以@Service也会被SpringBoot扫描到，成为一个Bean。

@RequiredArgsConstructor
//翻译是“需求参数的构造方法”，意思是这个类的构造方法需要传入所有的final类型的参数。

public class CategoryServiceImpl implements CategoryService {

	private static final int MAX_LEVEL = 3;

	private final CategoryRepository categoryRepository;
	private final SpuRepository spuRepository;

	@Override
	@Transactional(readOnly = true)
	public List<CategoryNode> tree() {
		Map<Long, List<CategoryNode>> childrenByParent = new HashMap<>();
		for (Category category : categoryRepository.findByStatusOrderBySortAscIdAsc(EnableStatus.ENABLED)) {
			CategoryNode node = new CategoryNode(category.getId(), category.getParentId(), category.getName(),
					category.getLevel(), category.getSort(), category.getStatus(), new ArrayList<>());
			childrenByParent.computeIfAbsent(category.getParentId(), ignored -> new ArrayList<>()).add(node);
		}
		return childrenByParent.getOrDefault(0L, List.of()).stream()
				.map(root -> populateChildren(root, childrenByParent))
				.toList();
	}

	@Override
	@Transactional
	public Long create(CategoryCreate request) {
		Category parent = null;
		if (request.parentId() != 0L) {
			parent = categoryRepository.findById(request.parentId())
					.orElseThrow(() -> new IllegalArgumentException("父分类不存在"));
			if (parent.getStatus() != EnableStatus.ENABLED) {
				throw new IllegalArgumentException("父分类未启用");
			}
		}
		int level = parent == null ? 1 : parent.getLevel() + 1;
		if (level > MAX_LEVEL) {
			throw new IllegalArgumentException("分类最多支持三级");
		}
		if (categoryRepository.existsByParentIdAndNameIgnoreCase(request.parentId(), request.name().trim())) {
			throw new IllegalArgumentException("同一父分类下不能有重名分类");
		}
		Category category = new Category();
		category.setParentId(request.parentId());
		category.setName(request.name().trim());
		category.setLevel(level);
		category.setSort(request.sort() == null ? 0 : request.sort());
		category.setStatus(EnableStatus.ENABLED);
		return categoryRepository.save(category).getId();
	}

	@Override
	@Transactional
	public void update(CategoryUpdate request) {
		Category category = categoryRepository.findById(request.id())
				.orElseThrow(() -> new IllegalArgumentException("分类不存在"));
		if (categoryRepository.existsByParentIdAndNameIgnoreCaseAndIdNot(category.getParentId(),
				request.name().trim(), category.getId())) {
			throw new IllegalArgumentException("同一父分类下不能有重名分类");
		}
		category.setName(request.name().trim());
		category.setSort(request.sort() == null ? 0 : request.sort());
		category.setStatus(request.status());
		categoryRepository.save(category);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("分类不存在"));
		if (categoryRepository.existsByParentId(id)) {
			throw new IllegalArgumentException("分类下仍有子分类，不能删除");
		}
		if (spuRepository.existsByCategoryIdAndDeleted(id, 0)) {
			throw new IllegalArgumentException("分类下仍有商品，不能删除");
		}
		categoryRepository.delete(category);
	}

	private CategoryNode populateChildren(CategoryNode node, Map<Long, List<CategoryNode>> childrenByParent) {
		List<CategoryNode> children = childrenByParent.getOrDefault(node.id(), List.of()).stream()
				.map(child -> populateChildren(child, childrenByParent))
				.sorted(Comparator.comparing(CategoryNode::sort).thenComparing(CategoryNode::id))
				.toList();
		return new CategoryNode(node.id(), node.parentId(), node.name(), node.level(), node.sort(), node.status(),
				children);
	}
}
