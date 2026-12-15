package com.pig4cloud.pig.product.controller;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.HasPermission;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuOffline;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuPageQuery;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuUpdate;
import com.pig4cloud.pig.product.dto.ProductViews.PageResult;
import com.pig4cloud.pig.product.dto.ProductViews.SpuDetailView;
import com.pig4cloud.pig.product.dto.ProductViews.SpuListView;
import com.pig4cloud.pig.product.service.SpuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/spu")
@RequiredArgsConstructor
@Tag(name = "SPU 管理", description = "商品 SPU 维护、发布与下架")
public class SpuController {

	private final SpuService spuService;

	@PostMapping
	@HasPermission("product:spu:create")
	@Operation(summary = "创建 SPU 草稿")
	public R<Long> create(@Valid @RequestBody SpuCreate request) {
		return R.ok(spuService.create(request));
	}

	@PutMapping
	@HasPermission("product:spu:update")
	@Operation(summary = "更新 SPU")
	public R<Void> update(@Valid @RequestBody SpuUpdate request) {
		spuService.update(request);
		return R.ok();
	}

	@GetMapping
	@HasPermission("product:spu:query")
	@Operation(summary = "分页查询 SPU")
	public R<PageResult<SpuListView>> page(@Valid SpuPageQuery query) {
		return R.ok(spuService.page(query));
	}

	@GetMapping("/{id}")
	@HasPermission("product:spu:query")
	@Operation(summary = "查询 SPU 详情")
	public R<SpuDetailView> detail(@PathVariable Long id) {
		return R.ok(spuService.detail(id));
	}

	@PostMapping("/{id}/publish")
	@HasPermission("product:spu:publish")
	@Operation(summary = "发布 SPU")
	public R<Void> publish(@PathVariable Long id) {
		spuService.publish(id);
		return R.ok();
	}

	@PostMapping("/{id}/offline")
	@HasPermission("product:spu:offline")
	@Operation(summary = "下架 SPU")
	public R<Void> offline(@PathVariable Long id, @Valid @RequestBody SpuOffline request) {
		spuService.offline(id, request);
		return R.ok();
	}

	@PostMapping("/{id}/online")
	@HasPermission("product:spu:online")
	@Operation(summary = "重新上架 SPU")
	public R<Void> online(@PathVariable Long id) {
		spuService.online(id);
		return R.ok();
	}

	@DeleteMapping("/{id}")
	@HasPermission("product:spu:delete")
	@Operation(summary = "逻辑删除 SPU")
	public R<Void> delete(@PathVariable Long id) {
		spuService.delete(id);
		return R.ok();
	}
}
