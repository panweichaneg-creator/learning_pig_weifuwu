package com.pig4cloud.pig.product.service;

import com.pig4cloud.pig.product.dto.ProductDtos.SkuBatchPrice;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.SkuUpdate;
import com.pig4cloud.pig.product.enums.SkuStatus;

public interface SkuService {

	Long create(SkuCreate request);

	void update(SkuUpdate request);

	void batchUpdatePrice(SkuBatchPrice request);

	void changeStatus(Long id, SkuStatus status);

	void delete(Long id);
}
