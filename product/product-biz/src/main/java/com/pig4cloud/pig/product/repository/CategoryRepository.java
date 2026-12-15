package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.Category;
import com.pig4cloud.pig.product.enums.EnableStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	List<Category> findByStatusOrderBySortAscIdAsc(EnableStatus status);

	boolean existsByParentId(Long parentId);

	boolean existsByParentIdAndNameIgnoreCaseAndIdNot(Long parentId, String name, Long id);

	boolean existsByParentIdAndNameIgnoreCase(Long parentId, String name);
}
