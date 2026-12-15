package com.pig4cloud.pig.product.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuBatchPrice;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuSpecInput;
import com.pig4cloud.pig.product.entity.Attribute;
import com.pig4cloud.pig.product.entity.Spu;
import com.pig4cloud.pig.product.enums.AttributeType;
import com.pig4cloud.pig.product.enums.EnableStatus;
import com.pig4cloud.pig.product.repository.AttributeRepository;
import com.pig4cloud.pig.product.repository.AttributeValueRepository;
import com.pig4cloud.pig.product.repository.SkuRepository;
import com.pig4cloud.pig.product.repository.SkuSpecRepository;
import com.pig4cloud.pig.product.repository.SpuRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SkuServiceImplTest {

	@Mock
	private SkuRepository skuRepository;

	@Mock
	private SkuSpecRepository skuSpecRepository;

	@Mock
	private SpuRepository spuRepository;

	@Mock
	private AttributeRepository attributeRepository;

	@Mock
	private AttributeValueRepository valueRepository;

	@Mock
	private ProductViewAssembler assembler;

	@InjectMocks
	private SkuServiceImpl skuService;

	@Test
	void createRejectsDuplicateSpecificationAttributesBeforeSavingSku() {
		Spu spu = new Spu();
		spu.setId(12L);
		spu.setDeleted(0);
		when(spuRepository.findActiveByIdForUpdate(12L)).thenReturn(Optional.of(spu));
		Attribute attribute = new Attribute();
		attribute.setId(5L);
		attribute.setType(AttributeType.SPEC);
		attribute.setStatus(EnableStatus.ENABLED);
		when(attributeRepository.findById(5L)).thenReturn(Optional.of(attribute));

		SkuCreate request = new SkuCreate(12L, new BigDecimal("10.00"), null, null, null, null, null,
				List.of(new SkuSpecInput(5L, 21L), new SkuSpecInput(5L, 22L)));

		assertThrows(IllegalArgumentException.class, () -> skuService.create(request));
		verify(skuRepository, never()).save(org.mockito.ArgumentMatchers.any());
	}

	@Test
	void batchPriceUpdateRejectsMissingSkuWithoutPartialWrites() {
		when(skuRepository.findByIdInAndDeleted(List.of(1L, 2L), 0))
				.thenReturn(List.of(new com.pig4cloud.pig.product.entity.Sku()));

		assertThrows(IllegalArgumentException.class,
				() -> skuService.batchUpdatePrice(new SkuBatchPrice(List.of(1L, 2L), new BigDecimal("8.50"))));
		verify(skuRepository, never()).saveAll(org.mockito.ArgumentMatchers.anyList());
	}
}
