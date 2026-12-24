package com.pig4cloud.pig.prod.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 新增/修改分类请求体：parentId=0 表示一级根分类。 */
public record SaveCategoryRequest(@NotBlank @Size(max = 50) String name, long parentId) {

}