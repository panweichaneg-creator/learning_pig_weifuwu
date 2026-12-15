package com.pig4cloud.pig.product.service;

import com.pig4cloud.pig.product.dto.ProductDtos.CategoryCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.CategoryUpdate;
import com.pig4cloud.pig.product.dto.ProductViews.CategoryNode;

import java.util.List;

public interface CategoryService {

	List<CategoryNode> tree();

	Long create(CategoryCreate request);

	void update(CategoryUpdate request);

	void delete(Long id);
}
