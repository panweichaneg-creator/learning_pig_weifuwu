package com.pig4cloud.pig.product.dto;

import com.pig4cloud.pig.product.enums.AttributeInputType;
import com.pig4cloud.pig.product.enums.AttributeType;
import com.pig4cloud.pig.product.enums.EnableStatus;
import com.pig4cloud.pig.product.enums.SkuStatus;
import com.pig4cloud.pig.product.enums.SpuStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public final class ProductDtos {

	private ProductDtos() {
	}

	public record CategoryCreate(
			@NotNull Long parentId,
			@NotBlank @Size(max = 64) String name,
			@Min(0) Integer sort) {
	}

	public record CategoryUpdate(
			@NotNull Long id,
			@NotBlank @Size(max = 64) String name,
			@Min(0) Integer sort,
			@NotNull EnableStatus status) {
	}

	public record AttributeValueInput(
			@NotBlank @Size(max = 128) String value,
			@Min(0) Integer sort) {
	}

	public record AttributeCreate(
			@NotBlank @Size(max = 64) String name,
			@NotNull AttributeType type,
			@NotNull AttributeInputType inputType,
			@Valid List<AttributeValueInput> values) {
	}

	public record SpuAttributeInput(
			@NotNull Long attributeId,
			List<Long> valueIds,
			@Size(max = 128) String customValue) {
	}

	public record SpuCreate(
			@NotBlank @Size(max = 128) String name,
			@NotNull Long categoryId,
			Long brandId,
			@Size(max = 512) String mainImage,
			String description,
			List<@NotBlank @Size(max = 512) String> bannerImages,
			@Valid List<SpuAttributeInput> attributes) {
	}

	public record SpuUpdate(
			@NotNull Long id,
			@NotBlank @Size(max = 128) String name,
			@NotNull Long categoryId,
			Long brandId,
			@Size(max = 512) String mainImage,
			String description,
			List<@NotBlank @Size(max = 512) String> bannerImages,
			@Valid List<SpuAttributeInput> attributes) {
	}

	public record SpuPageQuery(
			@Min(1) Integer page,
			@Min(1) @Max(200) Integer size,
			Long categoryId,
			SpuStatus status,
			String name) {
	}

	public record SpuOffline(@Size(max = 500) String reason) {
	}

	public record SkuSpecInput(@NotNull Long attributeId, @NotNull Long valueId) {
	}

	public record SkuCreate(
			@NotNull Long spuId,
			@NotNull @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 8, fraction = 2) BigDecimal salePrice,
			@DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal costPrice,
			@DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal marketPrice,
			@DecimalMin("0.00") @Digits(integer = 7, fraction = 3) BigDecimal weight,
			@Size(max = 512) String image,
			@Size(max = 64) String barcode,
			@Valid List<SkuSpecInput> specs) {
	}

	public record SkuUpdate(
			@NotNull Long id,
			@NotNull @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 8, fraction = 2) BigDecimal salePrice,
			@DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal costPrice,
			@DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal marketPrice,
			@DecimalMin("0.00") @Digits(integer = 7, fraction = 3) BigDecimal weight,
			@Size(max = 512) String image,
			@Size(max = 64) String barcode) {
	}

	public record SkuBatchPrice(
			@NotEmpty @Size(max = 500) List<@NotNull Long> skuIds,
			@NotNull @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 8, fraction = 2) BigDecimal salePrice) {
	}

	public record IdList(@NotEmpty @Size(max = 500) List<@NotNull Long> ids) {
	}

	public record TestEntityCreate(@NotBlank @Size(max = 512) String testContext) {
	}
}
