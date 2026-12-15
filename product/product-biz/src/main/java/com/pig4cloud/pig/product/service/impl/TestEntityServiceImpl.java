package com.pig4cloud.pig.product.service.impl;

import com.pig4cloud.pig.product.dto.ProductDtos.TestEntityCreate;
import com.pig4cloud.pig.product.entity.TestEntity;
import com.pig4cloud.pig.product.repository.TestEntityRepository;
import com.pig4cloud.pig.product.service.TestEntityService;
//service调用了entity，dto，repository以及service层的接口
// service层是业务逻辑的核心，
//controller层是对外提供接口的，entity是数据模型，repository是数据访问层，dto是数据传输对象。

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TestEntityServiceImpl implements TestEntityService {

	private final TestEntityRepository testEntityRepository;

	@Override
	@Transactional
	public Long create(TestEntityCreate request) {
		TestEntity entity = new TestEntity();
		entity.setTestContext(request.testContext().trim());
		//entity是数据模型。
		//通过set方法将dto中数据，也就是那个string类型的字符串。

		return testEntityRepository.save(entity).getId();
		//save方法，就是repository执行写入操作的一个方法？写入数据库的是一个对象，
	}
}
