package com.pig4cloud.pig.inv.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * PROD 商品服务客户端：INV 出入库前校验商品存在性（INV→PROD 强依赖）。
 * url 为空时按服务名 prod-biz 走 Nacos 发现；配置了 prod-biz.url 则直连。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 PROD/INV 子系统需求说明
@FeignClient(contextId = "remoteProdProductService", name = "prod-biz", url = "${prod-biz.url:}")
public interface RemoteProdProductService {

	/** PROD 商品接口返回裸 JSON（字段与 prod-biz 的 Product 一致：id/spuCode/name/status/...）。 */
	@GetMapping("/prod/products/{id}")
	Map<String, Object> getProduct(@PathVariable("id") long id);

}