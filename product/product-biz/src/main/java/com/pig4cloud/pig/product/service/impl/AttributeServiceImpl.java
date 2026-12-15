package com.pig4cloud.pig.product.service.impl;

import com.pig4cloud.pig.product.dto.ProductDtos.AttributeCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.AttributeValueInput;
import com.pig4cloud.pig.product.dto.ProductViews.AttributeValueView;
import com.pig4cloud.pig.product.dto.ProductViews.AttributeView;
import com.pig4cloud.pig.product.entity.Attribute;
import com.pig4cloud.pig.product.entity.AttributeValue;
import com.pig4cloud.pig.product.enums.AttributeInputType;
import com.pig4cloud.pig.product.enums.AttributeType;
import com.pig4cloud.pig.product.enums.EnableStatus;
import com.pig4cloud.pig.product.repository.AttributeRepository;
import com.pig4cloud.pig.product.repository.AttributeValueRepository;
import com.pig4cloud.pig.product.repository.SkuSpecRepository;
import com.pig4cloud.pig.product.repository.SpuAttributeRepository;
import com.pig4cloud.pig.product.service.AttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttributeServiceImpl implements AttributeService {

	private final AttributeRepository attributeRepository;
	private final AttributeValueRepository valueRepository;
	private final SpuAttributeRepository spuAttributeRepository;
	private final SkuSpecRepository skuSpecRepository;

	@Override
	@Transactional
	public Long create(AttributeCreate request) {
		List<AttributeValueInput> values = request.values() == null ? List.of() : request.values();
		if (request.inputType() == AttributeInputType.TEXT && !values.isEmpty()) {
			throw new IllegalArgumentException("文本属性不能预设选项值");
		}
		if (request.inputType() != AttributeInputType.TEXT && values.isEmpty()) {
			throw new IllegalArgumentException("选择型属性至少需要一个选项值");
		}
		if (values.stream().map(value -> value.value().trim().toLowerCase()).distinct().count() != values.size()) {
			throw new IllegalArgumentException("属性选项值不能重复");
		}

		Attribute attribute = new Attribute();
		attribute.setName(request.name().trim());
		attribute.setType(request.type());
		attribute.setInputType(request.inputType());
		attribute.setStatus(EnableStatus.ENABLED);
		attribute = attributeRepository.save(attribute);
		Long attributeId = attribute.getId();

		List<AttributeValue> entities = values.stream().map(input -> {
			AttributeValue value = new AttributeValue();
			value.setAttributeId(attributeId);
			value.setValue(input.value().trim());
			value.setSort(input.sort() == null ? 0 : input.sort());
			return value;
		}).toList();
		valueRepository.saveAll(entities);
		return attribute.getId();
	}

	@Override
	@Transactional(readOnly = true)
	public List<AttributeView> list(AttributeType type) {
		List<Attribute> attributes = type == null
				? attributeRepository.findAll()
				: attributeRepository.findByTypeOrderByIdAsc(type);
		Map<Long, List<AttributeValueView>> valuesByAttribute = valueRepository
				.findByAttributeIdInOrderByAttributeIdAscSortAscIdAsc(
						attributes.stream().map(Attribute::getId).toList())
				.stream()
				.collect(Collectors.groupingBy(AttributeValue::getAttributeId,
						Collectors.mapping(value -> new AttributeValueView(value.getId(), value.getValue(),
								value.getSort()), Collectors.toList())));
		return attributes.stream().map(attribute -> new AttributeView(attribute.getId(), attribute.getName(),
				attribute.getType(), attribute.getInputType(), attribute.getStatus(),
				valuesByAttribute.getOrDefault(attribute.getId(), List.of())))
				.toList();
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Attribute attribute = attributeRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("属性不存在"));
		if (spuAttributeRepository.existsByAttributeId(id) || skuSpecRepository.existsByAttributeId(id)) {
			throw new IllegalArgumentException("属性已被商品或 SKU 使用，不能删除");
		}
		valueRepository.deleteByAttributeId(id);
		attributeRepository.delete(attribute);
	}
}
