package com.pig4cloud.pig.bi.service;

import com.pig4cloud.pig.bi.model.MetricEvent;
import com.pig4cloud.pig.bi.repository.InMemoryBiRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * BI 单元测试：不启动 Spring 上下文，直接 new service + repository，
 * ObjectProvider 传入空实现模拟"SYS Feign 不可用"，验证聚合逻辑独立可跑。
 */
class BiServiceTest {

	private final InMemoryBiRepository repository = new InMemoryBiRepository();

	/** 空 ObjectProvider：getIfAvailable() 返回 null，模拟 SYS 客户端缺失。 */
	private static <T> ObjectProvider<T> emptyProvider() {
		return new ObjectProvider<>() {
			@Override
			public T getObject(Object... args) {
				return null;
			}

			@Override
			public T getIfAvailable() {
				return null;
			}

			@Override
			public T getIfUnique() {
				return null;
			}
		};
	}

	private BiService newService() {
		return new BiService(repository, emptyProvider());
	}

	@Test
	void kpiAggregatesCountsAndAverage() {
		BiService service = newService();
		service.recordEvent("GMV", 100, "user-1");
		service.recordEvent("GMV", 200, "user-1");
		service.recordEvent("UV", 1, "user-2");

		Map<String, Object> kpi = service.getKpi();
		assertEquals(3, kpi.get("totalEvents"));
		// (100 + 200 + 1) / 3
		assertEquals(100.3333d, (Double) kpi.get("averageValue"), 0.0001);

		@SuppressWarnings("unchecked")
		Map<String, Long> counts = (Map<String, Long>) kpi.get("metricCounts");
		assertEquals(2L, counts.get("GMV"));
		assertEquals(1L, counts.get("UV"));
	}

	@Test
	void userActivityCountsPerUser() {
		BiService service = newService();
		service.recordEvent("GMV", 50, "user-1");
		service.recordEvent("UV", 1, "user-1");
		service.recordEvent("UV", 2, "user-2");

		assertEquals(2L, service.getUserActivity("user-1").get("eventCount"));
		assertEquals(1L, service.getUserActivity("user-2").get("eventCount"));
		assertEquals(0L, service.getUserActivity("ghost").get("eventCount"));
	}

	@Test
	void reportContainsKpiAndActivities() {
		BiService service = newService();
		service.recordEvent("GMV", 80, "user-1");

		Map<String, Object> report = service.getReport();
		assertNotNull(report.get("kpi"));
		assertNotNull(report.get("userActivities"));
		assertEquals(0L, report.get("anonymousEvents"));

		@SuppressWarnings("unchecked")
		Map<String, Long> activities = (Map<String, Long>) report.get("userActivities");
		assertEquals(1L, activities.get("user-1"));

		@SuppressWarnings("unchecked")
		Map<String, Object> kpi = (Map<String, Object>) report.get("kpi");
		assertEquals(1, kpi.get("totalEvents"));
	}

	@Test
	void remoteSysUserDegradesGracefullyWithoutClient() {
		BiService service = newService();
		Map<String, Object> result = service.fetchRemoteSysUser(1);
		assertEquals(false, result.get("remote"));
		assertTrue(result.containsKey("message"));
	}

	@Test
	void recordEventReturnsStoredEvent() {
		BiService service = newService();
		MetricEvent event = service.recordEvent("PV", 7.5, "user-9");
		assertNotNull(event.getId());
		assertEquals("PV", event.getMetric());
		assertEquals(7.5d, event.getValue());
		assertEquals(1, repository.findAll().size());
	}

}