package com.pig4cloud.pig.product.controller;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.HasPermission;
import com.pig4cloud.pig.product.dto.ProductDtos.TestEntityCreate;
//controller同时调用dto和service层，那entity谁来调用呢？entity是由service层调用的，controller不直接调用entity。
import com.pig4cloud.pig.product.service.TestEntityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test-entity")
@RequiredArgsConstructor
@Tag(name = "测试实体", description = "TestEntity 数据写入测试")
public class TestEntityController {

	private final TestEntityService testEntityService;

	@PostMapping
	@HasPermission("product:test-entity:create")
	@Operation(summary = "新增测试实体")
	public R<Long> create(@Valid @RequestBody TestEntityCreate request) {
		return R.ok(testEntityService.create(request));
	}
}
