package com.pig4cloud.pig.product.controller;

import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.Inner;
import com.pig4cloud.pig.product.dto.ProductViews.SkuView;
import com.pig4cloud.pig.product.dto.ProductViews.SpuDetailView;
import com.pig4cloud.pig.product.enums.SpuStatus;
import com.pig4cloud.pig.product.service.ProductQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Validated
@Inner
@RestController
@RequestMapping("/inner/product")
@RequiredArgsConstructor
@Tag(name = "商品内部查询", description = "限受信任的微服务内部调用")
public class ProductQueryController {

	private final ProductQueryService productQueryService;

	@GetMapping("/spu/{id}")
	@Operation(summary = "内部查询 SPU")
	public R<SpuDetailView> getSpu(@PathVariable Long id) {
		return R.ok(productQueryService.getSpuForInner(id));
	}

	@PostMapping("/sku/batch")
	@Operation(summary = "内部批量查询 SKU")
	public R<List<SkuView>> batchGetSku(
			@RequestBody @NotNull @Size(max = 500) List<@NotNull Long> skuIds) {
		return R.ok(productQueryService.batchGetSku(skuIds));
	}

	@PostMapping("/spu/status")
	@Operation(summary = "内部批量查询 SPU 状态")
	public R<Map<Long, SpuStatus>> batchGetSpuStatus(
			@RequestBody @NotNull @Size(max = 500) List<@NotNull Long> spuIds) {
		return R.ok(productQueryService.batchGetSpuStatus(spuIds));
	}
}
