package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.SpuAttribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpuAttributeRepository extends JpaRepository<SpuAttribute, Long> {

	List<SpuAttribute> findBySpuIdOrderByIdAsc(Long spuId);

	boolean existsByAttributeId(Long attributeId);

	void deleteBySpuId(Long spuId);
}
