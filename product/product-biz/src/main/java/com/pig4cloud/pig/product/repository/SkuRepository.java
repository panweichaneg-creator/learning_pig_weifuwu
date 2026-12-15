package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.Sku;
import com.pig4cloud.pig.product.enums.SkuStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkuRepository extends JpaRepository<Sku, Long> {

	List<Sku> findBySpuIdAndDeletedOrderByIdAsc(Long spuId, Integer deleted);

	List<Sku> findByIdInAndDeleted(List<Long> ids, Integer deleted);

	long countBySpuIdAndStatusAndDeleted(Long spuId, SkuStatus status, Integer deleted);
}
