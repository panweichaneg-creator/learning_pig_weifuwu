package com.pig4cloud.pig.product.controller;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.HasPermission;
import com.pig4cloud.pig.product.dto.ProductDtos.CategoryCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.CategoryUpdate;
import com.pig4cloud.pig.product.dto.ProductViews.CategoryNode;
import com.pig4cloud.pig.product.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
//相当于@Controller和@ResponseBody的结合体。
//而@Controller又包含@Component注解，所以@RestController也会被SpringBoot扫描到，成为一个Bean。
//只要是使用了component注解的类，都会被SpringBoot扫描到，成为一个Bean。

@RequestMapping("/category")
@RequiredArgsConstructor
@Tag(name = "商品分类", description = "分类树与分类维护")
public class CategoryController {

	private final CategoryService categoryService;

	@GetMapping("/tree")
	@HasPermission("product:category:query")
	@Operation(summary = "查询启用分类树")
	public R<List<CategoryNode>> tree() {
		return R.ok(categoryService.tree());
	}

	@PostMapping
	@HasPermission("product:category:create")
	@Operation(summary = "新增分类")
	public R<Long> create(@Valid @RequestBody CategoryCreate request) {
		return R.ok(categoryService.create(request));
	}

	@PutMapping
	@HasPermission("product:category:update")
	@Operation(summary = "更新分类")
	public R<Void> update(@Valid @RequestBody CategoryUpdate request) {
		categoryService.update(request);
		return R.ok();
	}

	@DeleteMapping("/{id}")
	@HasPermission("product:category:delete")
	@Operation(summary = "删除分类")
	public R<Void> delete(@PathVariable Long id) {
		categoryService.delete(id);
		return R.ok();
	}
}
