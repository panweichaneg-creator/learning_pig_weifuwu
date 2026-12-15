package com.pig4cloud.pig.product.service.impl;

import com.pig4cloud.pig.product.entity.Category;
import com.pig4cloud.pig.product.entity.Spu;
import com.pig4cloud.pig.product.enums.EnableStatus;
import com.pig4cloud.pig.product.enums.SpuStatus;
import com.pig4cloud.pig.product.repository.AttributeRepository;
import com.pig4cloud.pig.product.repository.AttributeValueRepository;
import com.pig4cloud.pig.product.repository.BrandRepository;
import com.pig4cloud.pig.product.repository.CategoryRepository;
import com.pig4cloud.pig.product.repository.SkuRepository;
import com.pig4cloud.pig.product.repository.SpuAttributeRepository;
import com.pig4cloud.pig.product.repository.SpuImageRepository;
import com.pig4cloud.pig.product.repository.SpuRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpuServiceImplTest {

	@Mock
	private SpuRepository spuRepository;

	@Mock
	private SkuRepository skuRepository;

	@Mock
	private CategoryRepository categoryRepository;

	@Mock
	private BrandRepository brandRepository;

	@Mock
	private SpuImageRepository imageRepository;

	@Mock
	private SpuAttributeRepository spuAttributeRepository;

	@Mock
	private AttributeRepository attributeRepository;

	@Mock
	private AttributeValueRepository valueRepository;

	@Mock
	private ProductViewAssembler assembler;

	@InjectMocks
	private SpuServiceImpl spuService;

	@Test
	void publishRejectsProductsWithoutMainImage() {
		Spu spu = new Spu();
		spu.setId(3L);
		spu.setCategoryId(4L);
		spu.setStatus(SpuStatus.DRAFT);
		spu.setDeleted(0);
		when(spuRepository.findById(3L)).thenReturn(Optional.of(spu));
		Category category = new Category();
		category.setStatus(EnableStatus.ENABLED);
		when(categoryRepository.findById(4L)).thenReturn(Optional.of(category));

		assertThrows(IllegalArgumentException.class, () -> spuService.publish(3L));
		verify(skuRepository, never()).countBySpuIdAndStatusAndDeleted(3L,
				com.pig4cloud.pig.product.enums.SkuStatus.ENABLED, 0);
		verify(spuRepository, never()).save(spu);
	}
}
