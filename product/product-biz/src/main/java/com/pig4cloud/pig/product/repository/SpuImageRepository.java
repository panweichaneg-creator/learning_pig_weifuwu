package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.SpuImage;
import com.pig4cloud.pig.product.enums.ImageType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpuImageRepository extends JpaRepository<SpuImage, Long> {

	List<SpuImage> findBySpuIdOrderBySortAscIdAsc(Long spuId);

	void deleteBySpuId(Long spuId);

	void deleteBySpuIdAndType(Long spuId, ImageType type);
}
