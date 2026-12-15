package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.SkuSpec;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkuSpecRepository extends JpaRepository<SkuSpec, Long> {

	List<SkuSpec> findBySkuIdIn(List<Long> skuIds);

	boolean existsByAttributeId(Long attributeId);

	void deleteBySkuId(Long skuId);
}
