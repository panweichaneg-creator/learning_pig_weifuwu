package com.pig4cloud.pig.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Map;

/**
 * MKT 营销服务客户端：下单用券核销。
 * url 为空时按服务名 mkt-biz 走发现；配置了 mkt-biz.url（如 http://127.0.0.1:8030）则直连。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 ORDER/MEMBER 子系统需求说明
@FeignClient(contextId = "remoteMktCouponService", name = "mkt-biz", url = "${mkt-biz.url:}")
public interface RemoteMktCouponService {

	/** MKT 核销契约（与组员E对齐）：POST /mkt/coupons/{id}/use，券不存在或已用返回 4xx/5xx。 */
	@PostMapping("/mkt/coupons/{id}/use")
	Map<String, Object> useCoupon(@PathVariable("id") long couponId);

}