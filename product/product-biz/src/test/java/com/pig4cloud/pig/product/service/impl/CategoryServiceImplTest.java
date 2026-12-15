package com.pig4cloud.pig.product.service.impl;

import com.pig4cloud.pig.product.dto.ProductDtos.CategoryCreate;
import com.pig4cloud.pig.product.dto.ProductViews.CategoryNode;
import com.pig4cloud.pig.product.entity.Category;
import com.pig4cloud.pig.product.enums.EnableStatus;
import com.pig4cloud.pig.product.repository.CategoryRepository;
import com.pig4cloud.pig.product.repository.SpuRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

	@Mock
	private CategoryRepository categoryRepository;

	@Mock
	private SpuRepository spuRepository;

	@InjectMocks
	private CategoryServiceImpl categoryService;

	@Test
	void createRejectsAChildBelowMaximumDepth() {
		Category parent = new Category();
		parent.setId(9L);
		parent.setLevel(3);
		parent.setStatus(EnableStatus.ENABLED);
		when(categoryRepository.findById(9L)).thenReturn(Optional.of(parent));

		assertThrows(IllegalArgumentException.class,
				() -> categoryService.create(new CategoryCreate(9L, "Too deep", 0)));
		verify(categoryRepository, never()).save(org.mockito.ArgumentMatchers.any(Category.class));
	}

	@Test
	void treeBuildsNestedEnabledCategoriesInSortOrder() {
		Category root = category(1L, 0L, "Root", 1, 2);
		Category later = category(3L, 1L, "Later", 2, 5);
		Category earlier = category(2L, 1L, "Earlier", 2, 1);
		when(categoryRepository.findByStatusOrderBySortAscIdAsc(EnableStatus.ENABLED))
				.thenReturn(List.of(root, later, earlier));

		List<CategoryNode> tree = categoryService.tree();

		assertEquals(1, tree.size());
		assertEquals(List.of("Earlier", "Later"), tree.get(0).children().stream().map(CategoryNode::name).toList());
		assertEquals(1L, tree.get(0).children().get(0).parentId());
	}

	private Category category(Long id, Long parentId, String name, int level, int sort) {
		Category category = new Category();
		category.setId(id);
		category.setParentId(parentId);
		category.setName(name);
		category.setLevel(level);
		category.setSort(sort);
		category.setStatus(EnableStatus.ENABLED);
		return category;
	}
}
