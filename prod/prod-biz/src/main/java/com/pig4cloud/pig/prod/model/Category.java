package com.pig4cloud.pig.prod.model;

/**
 * 商品分类：三级自关联（parentId=0 为一级根分类）。
 */
public record Category(long id, String name, long parentId) {

}