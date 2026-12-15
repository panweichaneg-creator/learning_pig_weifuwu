package com.pig4cloud.pig.product.service.impl;

import com.pig4cloud.pig.product.dto.ProductDtos.SkuBatchPrice;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuSpecInput;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuUpdate;
import com.pig4cloud.pig.product.entity.Attribute;
import com.pig4cloud.pig.product.entity.AttributeValue;
import com.pig4cloud.pig.product.entity.Sku;
import com.pig4cloud.pig.product.entity.SkuSpec;
import com.pig4cloud.pig.product.entity.Spu;
import com.pig4cloud.pig.product.enums.AttributeType;
import com.pig4cloud.pig.product.enums.EnableStatus;
import com.pig4cloud.pig.product.enums.SkuStatus;
import com.pig4cloud.pig.product.enums.SpuStatus;
import com.pig4cloud.pig.product.repository.AttributeRepository;
import com.pig4cloud.pig.product.repository.AttributeValueRepository;
import com.pig4cloud.pig.product.repository.SkuRepository;
import com.pig4cloud.pig.product.repository.SkuSpecRepository;
import com.pig4cloud.pig.product.repository.SpuRepository;
import com.pig4cloud.pig.product.service.SkuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SkuServiceImpl implements SkuService {

	private final SkuRepository skuRepository;
	private final SkuSpecRepository skuSpecRepository;
	private final SpuRepository spuRepository;
	private final AttributeRepository attributeRepository;
	private final AttributeValueRepository valueRepository;
	private final ProductViewAssembler assembler;

	@Override
	@Transactional
	public Long create(SkuCreate request) {
		Spu spu = spuRepository.findActiveByIdForUpdate(request.spuId())
				.orElseThrow(() -> new IllegalArgumentException("SPU 不存在"));
		Map<Long, AttributeValue> selectedValues = validateSpecs(request.specs());
		String specJson = makeSpecJson(request.specs(), selectedValues);
		List<String> identity = canonicalSpecIdentity(request.specs());
		for (Sku existing : skuRepository.findBySpuIdAndDeletedOrderByIdAsc(spu.getId(), 0)) {
			List<String> existingIdentity = skuSpecRepository.findBySkuIdIn(List.of(existing.getId())).stream()
					.map(spec -> spec.getAttributeId() + ":" + spec.getValueId())
					.sorted()
					.toList();
			if (existingIdentity.equals(identity)) {
				throw new IllegalArgumentException("该规格组合的 SKU 已存在");
			}
		}

		Sku sku = new Sku();
		sku.setSpuId(spu.getId());
		sku.setSkuCode("SKU" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase());
		sku.setSpecJson(specJson);
		sku.setImage(StringUtils.hasText(request.image()) ? request.image() : spu.getMainImage());
		sku.setSalePrice(request.salePrice());
		sku.setCostPrice(request.costPrice());
		sku.setMarketPrice(request.marketPrice());
		sku.setWeight(request.weight());
		sku.setBarcode(request.barcode());
		sku.setStatus(SkuStatus.ENABLED);
		sku = skuRepository.save(sku);
		Long skuId = sku.getId();

		List<SkuSpec> relations = (request.specs() == null ? List.<SkuSpecInput>of() : request.specs()).stream()
				.map(input -> {
					SkuSpec spec = new SkuSpec();
					spec.setSkuId(skuId);
					spec.setAttributeId(input.attributeId());
					spec.setValueId(input.valueId());
					return spec;
				})
				.toList();
		skuSpecRepository.saveAll(relations);
		refreshPrice(spu.getId());
		return sku.getId();
	}

	@Override
	@Transactional
	public void update(SkuUpdate request) {
		Sku sku = getActiveSku(request.id());
		sku.setSalePrice(request.salePrice());
		if (request.costPrice() != null) {
			sku.setCostPrice(request.costPrice());
		}
		if (request.marketPrice() != null) {
			sku.setMarketPrice(request.marketPrice());
		}
		if (request.weight() != null) {
			sku.setWeight(request.weight());
		}
		if (request.image() != null) {
			sku.setImage(request.image());
		}
		if (request.barcode() != null) {
			sku.setBarcode(request.barcode());
		}
		skuRepository.save(sku);
		refreshPrice(sku.getSpuId());
	}

	@Override
	@Transactional
	public void batchUpdatePrice(SkuBatchPrice request) {
		if (new HashSet<>(request.skuIds()).size() != request.skuIds().size()) {
			throw new IllegalArgumentException("SKU ID 不能重复");
		}
		List<Sku> skus = skuRepository.findByIdInAndDeleted(request.skuIds(), 0);
		if (skus.size() != request.skuIds().size()) {
			throw new IllegalArgumentException("部分 SKU 不存在或已删除，未执行批量改价");
		}
		skus.forEach(sku -> sku.setSalePrice(request.salePrice()));
		skuRepository.saveAll(skus);
		skus.stream().map(Sku::getSpuId).distinct().forEach(this::refreshPrice);
	}

	@Override
	@Transactional
	public void changeStatus(Long id, SkuStatus status) {
		Sku sku = getActiveSku(id);
		if (status == null) {
			throw new IllegalArgumentException("SKU 状态不能为空");
		}
		if (status == SkuStatus.DISABLED && sku.getStatus() == SkuStatus.ENABLED) {
			Spu spu = getActiveSpu(sku.getSpuId());
			if (spu.getStatus() == SpuStatus.PUBLISHED
					&& skuRepository.countBySpuIdAndStatusAndDeleted(spu.getId(), SkuStatus.ENABLED, 0) <= 1) {
				throw new IllegalArgumentException("已发布商品至少保留一个启用 SKU");
			}
		}
		sku.setStatus(status);
		skuRepository.save(sku);
		refreshPrice(sku.getSpuId());
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Sku sku = getActiveSku(id);
		if (sku.getStatus() == SkuStatus.ENABLED) {
			Spu spu = getActiveSpu(sku.getSpuId());
			if (spu.getStatus() == SpuStatus.PUBLISHED
					&& skuRepository.countBySpuIdAndStatusAndDeleted(spu.getId(), SkuStatus.ENABLED, 0) <= 1) {
				throw new IllegalArgumentException("已发布商品至少保留一个启用 SKU");
			}
		}
		sku.setDeleted(1);
		skuRepository.save(sku);
		refreshPrice(sku.getSpuId());
	}

	private Map<Long, AttributeValue> validateSpecs(List<SkuSpecInput> inputs) {
		if (inputs == null || inputs.isEmpty()) {
			return Map.of();
		}
		HashSet<Long> attributeIds = new HashSet<>();
		Map<Long, AttributeValue> values = new LinkedHashMap<>();
		for (SkuSpecInput input : inputs) {
			if (!attributeIds.add(input.attributeId())) {
				throw new IllegalArgumentException("SKU 规格属性不能重复");
			}
			Attribute attribute = attributeRepository.findById(input.attributeId())
					.orElseThrow(() -> new IllegalArgumentException("SKU 规格属性不存在"));
			if (attribute.getType() != AttributeType.SPEC || attribute.getStatus() != EnableStatus.ENABLED) {
				throw new IllegalArgumentException("只能选择已启用的规格属性");
			}
			AttributeValue value = valueRepository.findById(input.valueId())
					.orElseThrow(() -> new IllegalArgumentException("SKU 规格值不存在"));
			if (!value.getAttributeId().equals(attribute.getId())) {
				throw new IllegalArgumentException("SKU 规格值不属于所选属性");
			}
			values.put(input.attributeId(), value);
		}
		return values;
	}

	private String makeSpecJson(List<SkuSpecInput> specs, Map<Long, AttributeValue> values) {
		if (specs == null || specs.isEmpty()) {
			return "{}";
		}
		Map<String, String> display = new LinkedHashMap<>();
		for (SkuSpecInput spec : specs) {
			Attribute attribute = attributeRepository.findById(spec.attributeId()).orElseThrow();
			display.put(attribute.getName(), values.get(spec.attributeId()).getValue());
		}
		return assembler.toJson(display);
	}

	private List<String> canonicalSpecIdentity(List<SkuSpecInput> specs) {
		return (specs == null ? List.<SkuSpecInput>of() : specs).stream()
				.map(spec -> spec.attributeId() + ":" + spec.valueId())
				.sorted()
				.toList();
	}

	private void refreshPrice(Long spuId) {
		Spu spu = getActiveSpu(spuId);
		List<BigDecimal> prices = skuRepository.findBySpuIdAndDeletedOrderByIdAsc(spuId, 0).stream()
				.filter(sku -> sku.getStatus() == SkuStatus.ENABLED)
				.map(Sku::getSalePrice)
				.toList();
		if (prices.isEmpty()) {
			spu.setPriceMin(null);
			spu.setPriceMax(null);
		}
		else {
			spu.setPriceMin(prices.stream().min(Comparator.naturalOrder()).orElseThrow());
			spu.setPriceMax(prices.stream().max(Comparator.naturalOrder()).orElseThrow());
		}
		spuRepository.save(spu);
	}

	private Sku getActiveSku(Long id) {
		Sku sku = skuRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("SKU 不存在"));
		if (sku.getDeleted() != null && sku.getDeleted() != 0) {
			throw new IllegalArgumentException("SKU 不存在");
		}
		return sku;
	}

	private Spu getActiveSpu(Long id) {
		Spu spu = spuRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("SPU 不存在"));
		if (spu.getDeleted() != null && spu.getDeleted() != 0) {
			throw new IllegalArgumentException("SPU 不存在");
		}
		return spu;
	}
}
