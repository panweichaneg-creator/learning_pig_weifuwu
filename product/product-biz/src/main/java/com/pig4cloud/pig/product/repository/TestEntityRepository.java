package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.TestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestEntityRepository extends JpaRepository<TestEntity, Long> {


}