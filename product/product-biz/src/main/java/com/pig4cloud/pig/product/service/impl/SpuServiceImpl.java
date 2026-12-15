package com.pig4cloud.pig.product.service.impl;

import com.pig4cloud.pig.product.dto.ProductDtos.SpuAttributeInput;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuOffline;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuPageQuery;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuUpdate;
import com.pig4cloud.pig.product.dto.ProductViews.AttributeValueView;
import com.pig4cloud.pig.product.dto.ProductViews.PageResult;
import com.pig4cloud.pig.product.dto.ProductViews.SpuAttributeView;
import com.pig4cloud.pig.product.dto.ProductViews.SpuDetailView;
import com.pig4cloud.pig.product.dto.ProductViews.SpuListView;
import com.pig4cloud.pig.product.entity.Attribute;
import com.pig4cloud.pig.product.entity.AttributeValue;
import com.pig4cloud.pig.product.entity.Category;
import com.pig4cloud.pig.product.entity.Sku;
import com.pig4cloud.pig.product.entity.Spu;
import com.pig4cloud.pig.product.entity.SpuAttribute;
import com.pig4cloud.pig.product.entity.SpuImage;
import com.pig4cloud.pig.product.enums.AttributeInputType;
import com.pig4cloud.pig.product.enums.AttributeType;
import com.pig4cloud.pig.product.enums.EnableStatus;
import com.pig4cloud.pig.product.enums.ImageType;
import com.pig4cloud.pig.product.enums.SkuStatus;
import com.pig4cloud.pig.product.enums.SpuStatus;
import com.pig4cloud.pig.product.repository.AttributeRepository;
import com.pig4cloud.pig.product.repository.AttributeValueRepository;
import com.pig4cloud.pig.product.repository.BrandRepository;
import com.pig4cloud.pig.product.repository.CategoryRepository;
import com.pig4cloud.pig.product.repository.SkuRepository;
import com.pig4cloud.pig.product.repository.SpuAttributeRepository;
import com.pig4cloud.pig.product.repository.SpuImageRepository;
import com.pig4cloud.pig.product.repository.SpuRepository;
import com.pig4cloud.pig.product.service.SpuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpuServiceImpl implements SpuService {

	private final SpuRepository spuRepository;
	private final SkuRepository skuRepository;
	private final CategoryRepository categoryRepository;
	private final BrandRepository brandRepository;
	private final SpuImageRepository imageRepository;
	private final SpuAttributeRepository spuAttributeRepository;
	private final AttributeRepository attributeRepository;
	private final AttributeValueRepository valueRepository;
	private final ProductViewAssembler assembler;

	@Override
	@Transactional
	public Long create(SpuCreate request) {
		requireEnabledCategory(request.categoryId());
		requireEnabledBrand(request.brandId());
		validateSpuAttributes(request.attributes());

		Spu spu = new Spu();
		spu.setSpuCode("SPU" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase());
		spu.setName(request.name().trim());
		spu.setCategoryId(request.categoryId());
		spu.setBrandId(request.brandId());
		spu.setMainImage(request.mainImage());
		spu.setDescription(request.description());
		spu.setStatus(SpuStatus.DRAFT);
		spu = spuRepository.save(spu);
		replaceImages(spu, request.mainImage(), request.bannerImages());
		replaceAttributes(spu.getId(), request.attributes());
		return spu.getId();
	}

	@Override
	@Transactional
	public void update(SpuUpdate request) {
		Spu spu = getActiveSpu(request.id());
		requireEnabledCategory(request.categoryId());
		requireEnabledBrand(request.brandId());
		if (spu.getStatus() == SpuStatus.PUBLISHED) {
			throw new IllegalArgumentException("已发布商品不能直接编辑，请先下架");
		}
		validateSpuAttributes(request.attributes());
		String previousMainImage = spu.getMainImage();
		String updatedMainImage = request.mainImage() == null ? previousMainImage : request.mainImage();
		spu.setName(request.name().trim());
		spu.setCategoryId(request.categoryId());
		spu.setBrandId(request.brandId());
		spu.setMainImage(updatedMainImage);
		spu.setDescription(request.description());
		spuRepository.save(spu);
		if (request.bannerImages() != null) {
			replaceImages(spu, updatedMainImage, request.bannerImages());
		}
		else if (!java.util.Objects.equals(previousMainImage, updatedMainImage)) {
			imageRepository.deleteBySpuIdAndType(spu.getId(), ImageType.MAIN);
			if (StringUtils.hasText(updatedMainImage)) {
				imageRepository.save(image(spu.getId(), updatedMainImage, 0, ImageType.MAIN));
			}
		}
		if (request.attributes() != null) {
			replaceAttributes(spu.getId(), request.attributes());
		}
	}

	@Override
	@Transactional(readOnly = true)
	public PageResult<SpuListView> page(SpuPageQuery query) {
		int page = query.page() == null ? 1 : query.page();
		int size = query.size() == null ? 20 : query.size();
		Specification<Spu> specification = (root, criteriaQuery, builder) -> {
			List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
			predicates.add(builder.equal(root.get("deleted"), 0));
			if (query.categoryId() != null) {
				predicates.add(builder.equal(root.get("categoryId"), query.categoryId()));
			}
			if (query.status() != null) {
				predicates.add(builder.equal(root.get("status"), query.status()));
			}
			if (StringUtils.hasText(query.name())) {
				predicates.add(builder.like(root.get("name"), "%" + query.name().trim() + "%"));
			}
			return builder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
		};
		Page<Spu> result = spuRepository.findAll(specification,
				PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id")));
		List<SpuListView> records = result.getContent().stream().map(spu -> new SpuListView(spu.getId(),
				spu.getSpuCode(), spu.getName(), spu.getCategoryId(), spu.getBrandId(), spu.getMainImage(),
				spu.getStatus(), spu.getPriceMin(), spu.getPriceMax(), spu.getCreatedAt())).toList();
		return new PageResult<>(page, size, result.getTotalElements(), result.getTotalPages(), records);
	}

	@Override
	@Transactional(readOnly = true)
	public SpuDetailView detail(Long id) {
		Spu spu = getActiveSpu(id);
		List<String> banners = imageRepository.findBySpuIdOrderBySortAscIdAsc(id).stream()
				.filter(image -> image.getType() == ImageType.BANNER)
				.map(SpuImage::getUrl)
				.toList();
		List<SpuAttribute> relations = spuAttributeRepository.findBySpuIdOrderByIdAsc(id);
		List<Long> attrIds = relations.stream().map(SpuAttribute::getAttributeId).distinct().toList();
		Map<Long, Attribute> attributes = attributeRepository.findAllById(attrIds).stream()
				.collect(java.util.stream.Collectors.toMap(Attribute::getId, item -> item));
		List<Long> valueIds = relations.stream().flatMap(relation -> assembler.readIds(relation.getValueIds()).stream())
				.distinct().toList();
		Map<Long, AttributeValue> values = valueRepository.findAllById(valueIds).stream()
				.collect(java.util.stream.Collectors.toMap(AttributeValue::getId, item -> item));
		List<SpuAttributeView> attributeViews = new ArrayList<>();
		for (SpuAttribute relation : relations) {
			Attribute attribute = attributes.get(relation.getAttributeId());
			if (attribute == null) {
				continue;
			}
			List<AttributeValueView> selected = assembler.readIds(relation.getValueIds()).stream()
					.map(values::get)
					.filter(value -> value != null)
					.map(value -> new AttributeValueView(value.getId(), value.getValue(), value.getSort()))
					.toList();
			attributeViews.add(new SpuAttributeView(attribute.getId(), attribute.getName(), relation.getCustomValue(),
					selected));
		}
		List<Sku> skus = skuRepository.findBySpuIdAndDeletedOrderByIdAsc(id, 0);
		return new SpuDetailView(spu.getId(), spu.getSpuCode(), spu.getName(), spu.getCategoryId(), spu.getBrandId(),
				spu.getMainImage(), spu.getDescription(), spu.getStatus(), spu.getPriceMin(), spu.getPriceMax(),
				banners, attributeViews, assembler.skuViews(skus));
	}

	@Override
	@Transactional
	public void publish(Long id) {
		Spu spu = getActiveSpu(id);
		if (spu.getStatus() != SpuStatus.DRAFT && spu.getStatus() != SpuStatus.PENDING_REVIEW) {
			throw new IllegalArgumentException("只有草稿或待审核商品可以发布");
		}
		validatePublishable(spu);
		spu.setStatus(SpuStatus.PUBLISHED);
		spuRepository.save(spu);
	}

	@Override
	@Transactional
	public void offline(Long id, SpuOffline request) {
		Spu spu = getActiveSpu(id);
		if (spu.getStatus() != SpuStatus.PUBLISHED) {
			throw new IllegalArgumentException("只有已发布商品可以下架");
		}
		spu.setStatus(SpuStatus.DISABLED);
		spuRepository.save(spu);
		log.info("SPU {} 下架，原因：{}", spu.getSpuCode(), request == null ? "" : request.reason());
	}

	@Override
	@Transactional
	public void online(Long id) {
		Spu spu = getActiveSpu(id);
		if (spu.getStatus() != SpuStatus.DISABLED) {
			throw new IllegalArgumentException("只有已停用商品可以重新发布");
		}
		validatePublishable(spu);
		spu.setStatus(SpuStatus.PUBLISHED);
		spuRepository.save(spu);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Spu spu = getActiveSpu(id);
		if (skuRepository.countBySpuIdAndStatusAndDeleted(id, SkuStatus.ENABLED, 0) > 0) {
			throw new IllegalArgumentException("商品仍有启用 SKU，不能删除");
		}
		spu.setDeleted(1);
		spuRepository.save(spu);
	}

	private void validatePublishable(Spu spu) {
		requireEnabledCategory(spu.getCategoryId());
		if (!StringUtils.hasText(spu.getMainImage())) {
			throw new IllegalArgumentException("发布商品必须设置主图");
		}
		if (skuRepository.countBySpuIdAndStatusAndDeleted(spu.getId(), SkuStatus.ENABLED, 0) == 0) {
			throw new IllegalArgumentException("发布商品至少需要一个启用 SKU");
		}
	}

	private void validateSpuAttributes(List<SpuAttributeInput> inputs) {
		if (inputs == null || inputs.isEmpty()) {
			return;
		}
		HashSet<Long> seen = new HashSet<>();
		for (SpuAttributeInput input : inputs) {
			if (!seen.add(input.attributeId())) {
				throw new IllegalArgumentException("商品属性不能重复");
			}
			Attribute attribute = attributeRepository.findById(input.attributeId())
					.orElseThrow(() -> new IllegalArgumentException("商品属性不存在"));
			if (attribute.getType() != AttributeType.PRODUCT || attribute.getStatus() != EnableStatus.ENABLED) {
				throw new IllegalArgumentException("只能选择已启用的商品属性");
			}
			List<Long> selected = input.valueIds() == null ? List.of() : input.valueIds();
			if (attribute.getInputType() == AttributeInputType.TEXT) {
				if (!selected.isEmpty() || !StringUtils.hasText(input.customValue())) {
					throw new IllegalArgumentException("文本属性必须填写自定义值，且不能选择预设选项");
				}
			}
			else {
				if (StringUtils.hasText(input.customValue()) || selected.isEmpty()
						|| new HashSet<>(selected).size() != selected.size()) {
					throw new IllegalArgumentException("选择型属性必须提供不重复的选项值");
				}
				if (attribute.getInputType() == AttributeInputType.SINGLE && selected.size() != 1) {
					throw new IllegalArgumentException("单选属性只能选择一个值");
				}
				if (valueRepository.findByAttributeIdAndIdIn(attribute.getId(), selected).size() != selected.size()) {
					throw new IllegalArgumentException("属性值不属于所选属性");
				}
			}
		}
	}

	private void replaceAttributes(Long spuId, List<SpuAttributeInput> inputs) {
		if (inputs == null) {
			return;
		}
		spuAttributeRepository.deleteBySpuId(spuId);
		List<SpuAttribute> relations = inputs.stream().map(input -> {
			SpuAttribute relation = new SpuAttribute();
			relation.setSpuId(spuId);
			relation.setAttributeId(input.attributeId());
			relation.setValueIds(assembler.toJson(input.valueIds() == null ? List.of() : input.valueIds()));
			relation.setCustomValue(input.customValue());
			return relation;
		}).toList();
		spuAttributeRepository.saveAll(relations);
	}

	private void replaceImages(Spu spu, String mainImage, List<String> banners) {
		imageRepository.deleteBySpuId(spu.getId());
		List<SpuImage> images = new ArrayList<>();
		if (StringUtils.hasText(mainImage)) {
			images.add(image(spu.getId(), mainImage, 0, ImageType.MAIN));
		}
		if (banners != null) {
			for (int i = 0; i < banners.size(); i++) {
				images.add(image(spu.getId(), banners.get(i), i, ImageType.BANNER));
			}
		}
		imageRepository.saveAll(images);
	}

	private SpuImage image(Long spuId, String url, int sort, ImageType type) {
		SpuImage image = new SpuImage();
		image.setSpuId(spuId);
		image.setUrl(url);
		image.setSort(sort);
		image.setType(type);
		return image;
	}

	private void requireEnabledCategory(Long categoryId) {
		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new IllegalArgumentException("商品分类不存在"));
		if (category.getStatus() != EnableStatus.ENABLED) {
			throw new IllegalArgumentException("商品分类未启用");
		}
	}

	private void requireEnabledBrand(Long brandId) {
		if (brandId != null && !brandRepository.existsByIdAndStatus(brandId, EnableStatus.ENABLED)) {
			throw new IllegalArgumentException("品牌不存在或未启用");
		}
	}

	private Spu getActiveSpu(Long id) {
		Spu spu = spuRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("SPU 不存在"));
		if (spu.getDeleted() != null && spu.getDeleted() != 0) {
			throw new IllegalArgumentException("SPU 不存在");
		}
		return spu;
	}
}
