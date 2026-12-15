package com.pig4cloud.pig.product.service;

import com.pig4cloud.pig.product.dto.ProductDtos.SpuCreate;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuOffline;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuPageQuery;
import com.pig4cloud.pig.product.dto.ProductDtos.SpuUpdate;
import com.pig4cloud.pig.product.dto.ProductViews.PageResult;
import com.pig4cloud.pig.product.dto.ProductViews.SpuDetailView;
import com.pig4cloud.pig.product.dto.ProductViews.SpuListView;

public interface SpuService {

	Long create(SpuCreate request);

	void update(SpuUpdate request);

	PageResult<SpuListView> page(SpuPageQuery query);

	SpuDetailView detail(Long id);

	void publish(Long id);

	void offline(Long id, SpuOffline request);

	void online(Long id);

	void delete(Long id);
}
