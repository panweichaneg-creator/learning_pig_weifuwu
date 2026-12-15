package com.pig4cloud.pig.product.controller;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.HasPermission;
import com.pig4cloud.pig.product.dto.ProductDtos.AttributeCreate;
import com.pig4cloud.pig.product.dto.ProductViews.AttributeView;
import com.pig4cloud.pig.product.enums.AttributeType;
import com.pig4cloud.pig.product.service.AttributeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/attribute")
@RequiredArgsConstructor
@Tag(name = "商品属性", description = "商品属性与规格属性维护")
public class AttributeController {

	private final AttributeService attributeService;

	@PostMapping
	@HasPermission("product:attribute:create")
	@Operation(summary = "新增属性及选项")
	public R<Long> create(@Valid @RequestBody AttributeCreate request) {
		return R.ok(attributeService.create(request));
	}

	@GetMapping
	@HasPermission("product:attribute:query")
	@Operation(summary = "查询属性列表")
	public R<List<AttributeView>> list(@RequestParam(required = false) AttributeType type) {
		return R.ok(attributeService.list(type));
	}

	@DeleteMapping("/{id}")
	@HasPermission("product:attribute:delete")
	@Operation(summary = "删除未使用属性")
	public R<Void> delete(@PathVariable Long id) {
		attributeService.delete(id);
		return R.ok();
	}
}
