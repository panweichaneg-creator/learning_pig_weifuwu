package com.pig4cloud.pig.prod.model;

import java.math.BigDecimal;
import java.util.List;

/** 分页查询结果：total 为满足条件的总数，页码从 1 开始。 */
public record PageResult<T>(List<T> records, long total, int page, int size) {

}