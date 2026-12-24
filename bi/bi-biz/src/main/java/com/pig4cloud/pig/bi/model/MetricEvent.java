package com.pig4cloud.pig.bi.model;

import java.time.Instant;

/** 指标事件点：由 POST /bi/events 上报，内存累积用于 KPI 汇总。 */
public class MetricEvent {

	private final long id;

	private final String metric;

	private final double value;

	private final Instant recordedAt;

	public MetricEvent(long id, String metric, double value, Instant recordedAt) {
		this.id = id;
		this.metric = metric;
		this.value = value;
		this.recordedAt = recordedAt;
	}

	public long getId() {
		return id;
	}

	public String getMetric() {
		return metric;
	}

	public double getValue() {
		return value;
	}

	public Instant getRecordedAt() {
		return recordedAt;
	}

}