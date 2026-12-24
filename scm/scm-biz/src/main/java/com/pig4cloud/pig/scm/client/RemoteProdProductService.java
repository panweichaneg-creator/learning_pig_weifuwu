package com.pig4cloud.pig.scm.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * PROD 商品服务客户端：采购明细的 skuId/productName 引用商品主数据。
 * url 为空时通过 Nacos 服务名 prod-biz 发现；配置了 prod-biz.url 则直连。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
@FeignClient(contextId = "remoteProdProductService", name = "prod-biz", url = "${prod-biz.url:}")
public interface RemoteProdProductService {

	/** PROD 返回裸 JSON（字段约定）：id / productCode / name / price 等，与组员B对齐。 */
	@GetMapping("/prod/products/{id}")
	Map<String, Object> getProduct(@PathVariable("id") long id);

}
