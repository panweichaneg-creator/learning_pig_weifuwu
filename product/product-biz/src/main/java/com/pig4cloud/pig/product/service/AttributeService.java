package com.pig4cloud.pig.product.service;

import com.pig4cloud.pig.product.dto.ProductDtos.AttributeCreate;
import com.pig4cloud.pig.product.dto.ProductViews.AttributeView;
import com.pig4cloud.pig.product.enums.AttributeType;

import java.util.List;

public interface AttributeService {

	Long create(AttributeCreate request);

	List<AttributeView> list(AttributeType type);

	void delete(Long id);
}
