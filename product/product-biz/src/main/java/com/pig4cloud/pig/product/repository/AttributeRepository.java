package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.Attribute;
import com.pig4cloud.pig.product.enums.AttributeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttributeRepository extends JpaRepository<Attribute, Long> {

	List<Attribute> findByTypeOrderByIdAsc(AttributeType type);
}
