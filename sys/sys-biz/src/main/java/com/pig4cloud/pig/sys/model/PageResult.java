package com.pig4cloud.pig.sys.model;

import java.util.List;

/** 简单分页结果（课程演示版，不引入 PageHelper/MyBatis）。 */
public class PageResult<T> {

	private final List<T> records;

	private final long total;

	private final int page;

	private final int size;

	public PageResult(List<T> records, long total, int page, int size) {
		this.records = records;
		this.total = total;
		this.page = page;
		this.size = size;
	}

	public List<T> getRecords() {
		return records;
	}

	public long getTotal() {
		return total;
	}

	public int getPage() {
		return page;
	}

	public int getSize() {
		return size;
	}

}