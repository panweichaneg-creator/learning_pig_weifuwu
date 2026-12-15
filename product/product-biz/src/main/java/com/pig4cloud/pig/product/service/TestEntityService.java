package com.pig4cloud.pig.product.service;

import com.pig4cloud.pig.product.dto.ProductDtos.TestEntityCreate;

public interface TestEntityService {

	Long create(TestEntityCreate request);
}
