package com.pig4cloud.pig.product.controller;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.HasPermission;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuBatchPrice;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuUpdate;
import com.pig4cloud.pig.product.enums.SkuStatus;
import com.pig4cloud.pig.product.service.SkuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sku")
@RequiredArgsConstructor
@Tag(name = "SKU 管理", description = "SKU 维护、批量改价与启停")
public class SkuController {

	private final SkuService skuService;

	@PostMapping
	@HasPermission("product:sku:create")
	@Operation(summary = "创建 SKU")
	public R<Long> create(@Valid @RequestBody SkuCreate request) {
		return R.ok(skuService.create(request));
	}

	@PutMapping
	@HasPermission("product:sku:update")
	@Operation(summary = "更新 SKU")
	public R<Void> update(@Valid @RequestBody SkuUpdate request) {
		skuService.update(request);
		return R.ok();
	}

	@PutMapping("/prices")
	@HasPermission("product:sku:price")
	@Operation(summary = "批量更新 SKU 售价")
	public R<Void> batchUpdatePrice(@Valid @RequestBody SkuBatchPrice request) {
		skuService.batchUpdatePrice(request);
		return R.ok();
	}

	@PutMapping("/{id}/status")
	@HasPermission("product:sku:status")
	@Operation(summary = "启用或停用 SKU")
	public R<Void> changeStatus(@PathVariable Long id, @RequestParam SkuStatus status) {
		skuService.changeStatus(id, status);
		return R.ok();
	}

	@DeleteMapping("/{id}")
	@HasPermission("product:sku:delete")
	@Operation(summary = "逻辑删除 SKU")
	public R<Void> delete(@PathVariable Long id) {
		skuService.delete(id);
		return R.ok();
	}
}
