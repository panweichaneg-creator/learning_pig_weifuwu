package com.pig4cloud.pig.mkt.api;

import com.pig4cloud.pig.mkt.model.CreateCampaignRequest;
import com.pig4cloud.pig.mkt.model.MarketingCampaign;
import com.pig4cloud.pig.mkt.model.TargetedIssueRequest;
import com.pig4cloud.pig.mkt.model.UserCoupon;
import com.pig4cloud.pig.mkt.service.MarketingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/mkt")
@Tag(name = "营销活动", description = "优惠券活动管理、发券与核销，支持按 BEHAV 用户画像定向投放")
public class MarketingController {

	private final MarketingService marketingService;

	public MarketingController(MarketingService marketingService) {
		this.marketingService = marketingService;
	}

	@PostMapping("/campaigns")
	@Operation(summary = "创建营销活动")
	public MarketingCampaign createCampaign(@Valid @RequestBody CreateCampaignRequest request) {
		return marketingService.createCampaign(request);
	}

	@GetMapping("/campaigns")
	@Operation(summary = "查询全部营销活动")
	public List<MarketingCampaign> listCampaigns() {
		return marketingService.listCampaigns();
	}

	@GetMapping("/campaigns/{id}")
	@Operation(summary = "查询营销活动详情")
	public MarketingCampaign getCampaign(@PathVariable long id) {
		return marketingService.getCampaign(id);
	}

	@PostMapping("/coupons/issue")
	@Operation(summary = "向用户发放优惠券（不校验行为定向）")
	public UserCoupon issueCoupon(@Valid @RequestBody TargetedIssueRequest request) {
		return marketingService.issueCoupon(request);
	}

	@PostMapping("/coupons/targeted-issue")
	@Operation(summary = "按用户行为画像定向发券（依赖 BEHAV 画像）")
	public List<UserCoupon> targetedIssue(@Valid @RequestBody TargetedIssueRequest request) {
		return marketingService.targetedIssue(request);
	}

	@GetMapping("/coupons")
	@Operation(summary = "查询用户优惠券，userId 为空时返回全部")
	public List<UserCoupon> listCoupons(@RequestParam(required = false) String userId) {
		return marketingService.listCoupons(userId);
	}

	@PostMapping("/coupons/{id}/use")
	@Operation(summary = "核销优惠券（模拟下单使用）")
	public UserCoupon useCoupon(@PathVariable long id) {
		return marketingService.useCoupon(id);
	}

	@GetMapping("/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}
}