package com.pig4cloud.pig.bi.model;

import jakarta.validation.constraints.NotBlank;

/** 指标事件上报请求体。userId 可选，用于用户活跃度统计。 */
public class RecordEventRequest {

	@NotBlank(message = "metric 不能为空")
	private String metric;

	private double value;

	private String userId;

	public RecordEventRequest() {
	}

	public RecordEventRequest(String metric, double value, String userId) {
		this.metric = metric;
		this.value = value;
		this.userId = userId;
	}

	public String getMetric() {
		return metric;
	}

	public void setMetric(String metric) {
		this.metric = metric;
	}

	public double getValue() {
		return value;
	}

	public void setValue(double value) {
		this.value = value;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

}