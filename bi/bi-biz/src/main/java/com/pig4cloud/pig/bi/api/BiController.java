package com.pig4cloud.pig.bi.api;

import com.pig4cloud.pig.bi.model.MetricEvent;
import com.pig4cloud.pig.bi.model.RecordEventRequest;
import com.pig4cloud.pig.bi.service.BiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * BI 接口：指标上报、KPI、用户活跃度、报表与健康检查。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SYS/BI 子系统需求说明
@RestController
@RequestMapping("/bi")
@Tag(name = "BI 商务智能", description = "指标事件采集、KPI 汇总与报表")
public class BiController {

	private final BiService biService;

	public BiController(BiService biService) {
		this.biService = biService;
	}

	@PostMapping("/events")
	@Operation(summary = "上报指标事件（metric + value，userId 可选）")
	public MetricEvent recordEvent(@Valid @RequestBody RecordEventRequest request) {
		return biService.recordEvent(request.getMetric(), request.getValue(), request.getUserId());
	}

	@GetMapping("/kpi")
	@Operation(summary = "KPI 汇总：总事件数、各 metric 计数、平均值")
	public Map<String, Object> kpi() {
		return biService.getKpi();
	}

	@GetMapping("/activity/{userId}")
	@Operation(summary = "查询用户活跃度（事件次数）")
	public Map<String, Object> activity(@PathVariable String userId) {
		return biService.getUserActivity(userId);
	}

	@GetMapping("/report")
	@Operation(summary = "拼装报表：KPI + 用户活跃度排行")
	public Map<String, Object> report() {
		return biService.getReport();
	}

	@GetMapping("/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}

}