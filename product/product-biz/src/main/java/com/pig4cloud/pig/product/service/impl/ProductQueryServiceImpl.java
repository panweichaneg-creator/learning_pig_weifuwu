package com.pig4cloud.pig.product.service.impl;

import com.pig4cloud.pig.product.dto.ProductViews.SkuView;
import com.pig4cloud.pig.product.dto.ProductViews.SpuDetailView;
import com.pig4cloud.pig.product.entity.Sku;
import com.pig4cloud.pig.product.entity.Spu;
import com.pig4cloud.pig.product.enums.SkuStatus;
import com.pig4cloud.pig.product.enums.SpuStatus;
import com.pig4cloud.pig.product.repository.SkuRepository;
import com.pig4cloud.pig.product.repository.SpuRepository;
import com.pig4cloud.pig.product.service.ProductQueryService;
import com.pig4cloud.pig.product.service.SpuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductQueryServiceImpl implements ProductQueryService {

	private final SpuRepository spuRepository;
	private final SkuRepository skuRepository;
	private final SpuService spuService;
	private final ProductViewAssembler assembler;

	@Override
	@Transactional(readOnly = true)
	public SpuDetailView getSpuForInner(Long id) {
		if (id == null) {
			return null;
		}
		return spuRepository.findById(id)
				.filter(spu -> spu.getDeleted() == null || spu.getDeleted() == 0)
				.map(spu -> spuService.detail(id))
				.orElse(null);
	}

	@Override
	@Transactional(readOnly = true)
	public List<SkuView> batchGetSku(List<Long> skuIds) {
		if (skuIds == null || skuIds.isEmpty()) {
			return List.of();
		}
		List<Long> distinctIds = skuIds.stream().filter(id -> id != null).distinct().toList();
		if (distinctIds.isEmpty()) {
			return List.of();
		}
		List<Sku> skus = skuRepository.findByIdInAndDeleted(distinctIds, 0).stream()
				.filter(sku -> sku.getStatus() == SkuStatus.ENABLED)
				.toList();
		Map<Long, Spu> spus = spuRepository.findAllById(skus.stream().map(Sku::getSpuId).distinct().toList()).stream()
				.filter(spu -> spu.getDeleted() == null || spu.getDeleted() == 0)
				.filter(spu -> spu.getStatus() == SpuStatus.PUBLISHED)
				.collect(Collectors.toMap(Spu::getId, Function.identity()));
		Map<Long, Sku> eligibleSkus = skus.stream()
				.filter(sku -> spus.containsKey(sku.getSpuId()))
				.collect(Collectors.toMap(Sku::getId, Function.identity()));
		List<Sku> inRequestOrder = skuIds.stream()
				.filter(java.util.Objects::nonNull)
				.distinct()
				.map(eligibleSkus::get)
				.filter(java.util.Objects::nonNull)
				.toList();
		return assembler.skuViews(inRequestOrder);
	}

	@Override
	@Transactional(readOnly = true)
	public Map<Long, SpuStatus> batchGetSpuStatus(List<Long> spuIds) {
		if (spuIds == null || spuIds.isEmpty()) {
			return Map.of();
		}
		return spuRepository.findAllById(spuIds.stream().filter(id -> id != null).distinct().toList()).stream()
				.filter(spu -> spu.getDeleted() == null || spu.getDeleted() == 0)
				.collect(Collectors.toMap(Spu::getId, Spu::getStatus));
	}
}
