package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.AttributeValue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttributeValueRepository extends JpaRepository<AttributeValue, Long> {

	List<AttributeValue> findByAttributeIdOrderBySortAscIdAsc(Long attributeId);

	List<AttributeValue> findByAttributeIdInOrderByAttributeIdAscSortAscIdAsc(List<Long> attributeIds);

	List<AttributeValue> findByAttributeIdAndIdIn(Long attributeId, List<Long> ids);

	boolean existsByAttributeIdAndValueIgnoreCase(Long attributeId, String value);

	void deleteByAttributeId(Long attributeId);
}
