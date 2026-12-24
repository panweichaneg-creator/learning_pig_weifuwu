package com.pig4cloud.pig.bi.repository;

import com.pig4cloud.pig.bi.model.MetricEvent;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存指标仓储：事件点按时间倒序累积。演示用，重启即清空。
 */
@Repository
public class InMemoryBiRepository {

	private final AtomicLong idGenerator = new AtomicLong();

	private final ConcurrentLinkedDeque<MetricEvent> events = new ConcurrentLinkedDeque<>();

	public MetricEvent save(String metric, double value) {
		MetricEvent event = new MetricEvent(idGenerator.incrementAndGet(), metric, value, Instant.now());
		events.addFirst(event);
		return event;
	}

	public List<MetricEvent> findAll() {
		return List.copyOf(events);
	}

	/** 按 metric 过滤事件。 */
	public List<MetricEvent> findByMetric(String metric) {
		return events.stream().filter(event -> event.getMetric().equals(metric)).toList();
	}

}