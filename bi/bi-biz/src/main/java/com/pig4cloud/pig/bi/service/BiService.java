package com.pig4cloud.pig.bi.service;

import com.pig4cloud.pig.bi.model.MetricEvent;
import com.pig4cloud.pig.bi.repository.InMemoryBiRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * BI 核心服务：指标事件记录、KPI 汇总、用户活跃度统计与报表拼装。
 * RemoteSysUserService 为可选依赖（ObjectProvider），SYS 不可达不影响 KPI/报表。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SYS/BI 子系统需求说明
@Service
public class BiService {

	private final InMemoryBiRepository repository;

	/** SYS Feign 客户端可能不存在（未启用/不可达），用 ObjectProvider 延迟获取。 */
	private final ObjectProvider<com.pig4cloud.pig.bi.client.RemoteSysUserService> remoteSysUserProvider;

	/** userId → 事件计数（用户活跃度）。 */
	private final Map<String, Long> userActivity = new ConcurrentHashMap<>();

	private final AtomicLong unknownUserEvents = new AtomicLong();

	public BiService(InMemoryBiRepository repository,
			ObjectProvider<com.pig4cloud.pig.bi.client.RemoteSysUserService> remoteSysUserProvider) {
		this.repository = repository;
		this.remoteSysUserProvider = remoteSysUserProvider;
	}

	public MetricEvent recordEvent(String metric, double value) {
		return repository.save(metric, value);
	}

	public MetricEvent recordEvent(String metric, double value, String userId) {
		MetricEvent event = repository.save(metric, value);
		if (userId != null && !userId.isBlank()) {
			userActivity.merge(userId.trim(), 1L, Long::sum);
		}
		else {
			unknownUserEvents.incrementAndGet();
		}
		return event;
	}

	public List<MetricEvent> listEvents() {
		return repository.findAll();
	}

	/** KPI 汇总：总事件数、各 metric 计数、全局平均值。 */
	public Map<String, Object> getKpi() {
		List<MetricEvent> events = repository.findAll();
		Map<String, Long> countsByMetric = events.stream()
				.collect(Collectors.groupingBy(MetricEvent::getMetric, Collectors.counting()));
		double average = events.stream().mapToDouble(MetricEvent::getValue).average().orElse(0d);
		Map<String, Object> kpi = new HashMap<>();
		kpi.put("totalEvents", events.size());
		kpi.put("metricCounts", countsByMetric);
		kpi.put("averageValue", average);
		return kpi;
	}

	/** 用户活跃度：该用户上报的事件次数。 */
	public Map<String, Object> getUserActivity(String userId) {
		Map<String, Object> activity = new HashMap<>();
		activity.put("userId", userId);
		activity.put("eventCount", userActivity.getOrDefault(userId.trim(), 0L));
		return activity;
	}

	/** 报表：KPI + 活跃度 TopN。SYS 可达时附带最近查询用户的回显信息（演示 Feign 链路）。 */
	public Map<String, Object> getReport() {
		Map<String, Object> report = new HashMap<>();
		report.put("kpi", getKpi());
		report.put("userActivities", userActivity.entrySet().stream()
				.sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(10)
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, java.util.LinkedHashMap::new)));
		report.put("anonymousEvents", unknownUserEvents.get());
		return report;
	}

	/** Feign 连通性演示：SYS 客户端不可用或调用失败时返回降级说明，不抛异常。 */
	public Map<String, Object> fetchRemoteSysUser(long userId) {
		Map<String, Object> result = new HashMap<>();
		com.pig4cloud.pig.bi.client.RemoteSysUserService client = remoteSysUserProvider.getIfAvailable();
		if (client == null) {
			result.put("remote", false);
			result.put("message", "SYS Feign 客户端不可用");
			return result;
		}
		try {
			result.put("remote", true);
			result.put("data", client.getUser(userId));
		}
		catch (RuntimeException e) {
			result.put("remote", false);
			result.put("message", "SYS 服务不可达: " + e.getMessage());
		}
		return result;
	}

}