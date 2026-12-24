package com.pig4cloud.pig.scm.model;

/**
 * 供应商档案：supplierCode 全局唯一（如 SUP001），contact/phone 为联系方式。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
public record Supplier(long id, String supplierCode, String name, String contact, String phone) {

}
