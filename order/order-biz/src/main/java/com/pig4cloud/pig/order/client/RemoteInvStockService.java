package com.pig4cloud.pig.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * INV 库存服务客户端：下单锁库存、取消解锁。
 * url 为空时按服务名 inv-biz 走发现；配置了 inv-biz.url（如 http://127.0.0.1:8060）则直连。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
@FeignClient(contextId = "remoteInvStockService", name = "inv-biz", url = "${inv-biz.url:}")
public interface RemoteInvStockService {

	/**
	 * 锁库存契约（与组员B对齐）：body {skuId, quantity}，成功返回 2xx；
	 * 库存不足 INV 应返回 4xx/5xx，ORDER 侧据此中止下单。
	 */
	@PostMapping("/inv/stock/lock")
	Map<String, Object> lockStock(@RequestBody Map<String, Object> body);

	/** 解锁契约（与组员B对齐）：取消订单时释放预占，body {skuId, quantity}。 */
	@PostMapping("/inv/stock/unlock")
	Map<String, Object> unlockStock(@RequestBody Map<String, Object> body);

}