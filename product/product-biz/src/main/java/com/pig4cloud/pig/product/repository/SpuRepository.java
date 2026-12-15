package com.pig4cloud.pig.product.repository;

import com.pig4cloud.pig.product.entity.Spu;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpuRepository extends JpaRepository<Spu, Long>, JpaSpecificationExecutor<Spu> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select spu from Spu spu where spu.id = :id and spu.deleted = 0")
	Optional<Spu> findActiveByIdForUpdate(@Param("id") Long id);

	boolean existsByCategoryIdAndDeleted(Long categoryId, Integer deleted);

	boolean existsByBrandIdAndDeleted(Long brandId, Integer deleted);
}
