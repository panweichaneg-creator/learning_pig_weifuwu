package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.Brand;
import com.pig4cloud.pig.product.enums.EnableStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {

	boolean existsByIdAndStatus(Long id, EnableStatus status);
}
