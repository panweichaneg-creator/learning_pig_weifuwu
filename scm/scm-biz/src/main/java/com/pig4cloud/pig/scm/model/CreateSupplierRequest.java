package com.pig4cloud.pig.scm.model;

import jakarta.validation.constraints.NotBlank;

/**
 * 创建供应商请求体。supplierCode 唯一性由服务层校验。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
public record CreateSupplierRequest(@NotBlank String supplierCode, @NotBlank String name, String contact, String phone) {

}
