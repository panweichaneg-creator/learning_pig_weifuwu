package com.pig4cloud.pig.prod.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * INV 库存服务客户端（PROD 侧仅用于上架前校验 SKU 可用库存）。
 * url 为空时按服务名 inv-biz 走 Nacos 发现；配置了 inv-biz.url 则直连。
 * PROD 通过 ObjectProvider 可选注入：INV 不可达/未部署时上架降级为"仅校验 SKU 存在"。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 PROD/INV 子系统需求说明
@FeignClient(contextId = "remoteInvStockService", name = "inv-biz", url = "${inv-biz.url:}")
public interface RemoteInvStockService {

	/** INV 库存接口返回裸 JSON（字段与 inv-biz 的 Inventory 一致：skuId/quantity/lockedQuantity/...）。 */
	@GetMapping("/inv/stock")
	Map<String, Object> queryStock(@RequestParam("skuId") long skuId);

}