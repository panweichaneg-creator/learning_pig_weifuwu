package com.pig4cloud.pig.product.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pig4cloud.pig.common.core.exception.CheckedException;
import com.pig4cloud.pig.product.dto.ProductViews.AttributeValueView;
import com.pig4cloud.pig.product.dto.ProductViews.SkuSpecView;
import com.pig4cloud.pig.product.dto.ProductViews.SkuView;
import com.pig4cloud.pig.product.entity.Attribute;
import com.pig4cloud.pig.product.entity.AttributeValue;
import com.pig4cloud.pig.product.entity.Sku;
import com.pig4cloud.pig.product.entity.SkuSpec;
import com.pig4cloud.pig.product.repository.AttributeRepository;
import com.pig4cloud.pig.product.repository.AttributeValueRepository;
import com.pig4cloud.pig.product.repository.SkuSpecRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
class ProductViewAssembler {

	private static final TypeReference<List<Long>> VALUE_IDS_TYPE = new TypeReference<>() {
	};

	private final AttributeRepository attributeRepository;
	private final AttributeValueRepository valueRepository;
	private final SkuSpecRepository skuSpecRepository;
	private final ObjectMapper objectMapper;

	List<SkuView> skuViews(List<Sku> skus) {
		if (skus.isEmpty()) {
			return List.of();
		}
		List<Long> skuIds = skus.stream().map(Sku::getId).toList();
		List<SkuSpec> specs = skuSpecRepository.findBySkuIdIn(skuIds);
		List<Long> attributeIds = specs.stream().map(SkuSpec::getAttributeId).distinct().toList();
		List<Long> valueIds = specs.stream().map(SkuSpec::getValueId).distinct().toList();
		Map<Long, Attribute> attributes = attributeRepository.findAllById(attributeIds).stream()
				.collect(java.util.stream.Collectors.toMap(Attribute::getId, item -> item));
		Map<Long, AttributeValue> values = valueRepository.findAllById(valueIds).stream()
				.collect(java.util.stream.Collectors.toMap(AttributeValue::getId, item -> item));
		Map<Long, List<SkuSpecView>> specsBySku = new LinkedHashMap<>();
		for (SkuSpec spec : specs) {
			Attribute attribute = attributes.get(spec.getAttributeId());
			AttributeValue value = values.get(spec.getValueId());
			if (attribute != null && value != null) {
				specsBySku.computeIfAbsent(spec.getSkuId(), ignored -> new ArrayList<>())
						.add(new SkuSpecView(attribute.getId(), attribute.getName(), value.getId(), value.getValue()));
			}
		}
		return skus.stream().map(sku -> new SkuView(sku.getId(), sku.getSkuCode(), sku.getSpecJson(),
				sku.getImage(), sku.getSalePrice(), sku.getMarketPrice(), sku.getWeight(), sku.getBarcode(),
				sku.getStatus(), specsBySku.getOrDefault(sku.getId(), List.of())))
				.toList();
	}

	String toJson(Object value) {
		try {
			return objectMapper.writeValueAsString(value);
		}
		catch (JsonProcessingException e) {
			throw new CheckedException("商品信息序列化失败", e);
		}
	}

	List<Long> readIds(String json) {
		if (json == null || json.isBlank()) {
			return List.of();
		}
		try {
			return objectMapper.readValue(json, VALUE_IDS_TYPE);
		}
		catch (IOException e) {
			throw new CheckedException("商品属性数据格式错误", e);
		}
	}
}
