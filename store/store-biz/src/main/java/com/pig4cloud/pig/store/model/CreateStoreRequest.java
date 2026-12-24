package com.pig4cloud.pig.store.model;

import jakarta.validation.constraints.NotBlank;

/**
 * 创建门店请求体。storeCode 需全组唯一，重复创建由服务层拒绝。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
public record CreateStoreRequest(@NotBlank String storeCode, @NotBlank String name, String address,
		@NotBlank String manager) {

}
