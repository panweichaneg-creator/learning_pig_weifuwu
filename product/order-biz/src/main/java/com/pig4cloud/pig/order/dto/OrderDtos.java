package com.pig4cloud.pig.order.dto;

import com.pig4cloud.pig.order.enums.OrderStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class OrderDtos {

	private OrderDtos() {
	}

	public record OrderCreate(
			@NotBlank @Size(max = 64) String orderNo,
			@NotBlank @Size(max = 128) String customerName,
			@NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal totalAmount) {
	}

	public record OrderUpdate(
			@NotBlank @Size(max = 64) String orderNo,
			@NotBlank @Size(max = 128) String customerName,
			@NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal totalAmount,
			@NotNull OrderStatus status) {
	}

	public record OrderView(Long id, String orderNo, String customerName, BigDecimal totalAmount, OrderStatus status) {
	}
}
