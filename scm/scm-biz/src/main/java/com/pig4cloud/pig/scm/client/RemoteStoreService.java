package com.pig4cloud.pig.scm.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * STORE 门店服务客户端：采购到货时校验/引用门店主数据。
 * url 为空时通过 Nacos 服务名 store-biz 发现；配置了 store-biz.url 则直连。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
@FeignClient(contextId = "remoteStoreService", name = "store-biz", url = "${store-biz.url:}")
public interface RemoteStoreService {

	/** STORE 返回裸 JSON（字段与 Store 模型一致）：id / storeCode / name / address / manager / status。 */
	@GetMapping("/store/stores/{id}")
	Map<String, Object> getStore(@PathVariable("id") long id);

}
