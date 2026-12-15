package com.pig4cloud.pig.product.service;

import com.pig4cloud.pig.product.dto.ProductViews.SkuView;
import com.pig4cloud.pig.product.dto.ProductViews.SpuDetailView;
import com.pig4cloud.pig.product.enums.SpuStatus;

import java.util.List;
import java.util.Map;

public interface ProductQueryService {

	SpuDetailView getSpuForInner(Long id);

	List<SkuView> batchGetSku(List<Long> skuIds);

	Map<Long, SpuStatus> batchGetSpuStatus(List<Long> spuIds);
}
