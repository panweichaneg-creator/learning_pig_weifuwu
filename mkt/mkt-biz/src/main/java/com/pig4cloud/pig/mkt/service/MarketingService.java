package com.pig4cloud.pig.mkt.service;

import com.pig4cloud.pig.mkt.client.RemoteBehaviorProfileService;
import com.pig4cloud.pig.mkt.model.CouponStatus;
import com.pig4cloud.pig.mkt.model.CreateCampaignRequest;
import com.pig4cloud.pig.mkt.model.MarketingCampaign;
import com.pig4cloud.pig.mkt.model.TargetedIssueRequest;
import com.pig4cloud.pig.mkt.model.UserCoupon;
import com.pig4cloud.pig.mkt.repository.InMemoryMarketingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MarketingService {

	private final InMemoryMarketingRepository repository;

	private final RemoteBehaviorProfileService behaviorProfileService;

	public MarketingService(InMemoryMarketingRepository repository, RemoteBehaviorProfileService behaviorProfileService) {
		this.repository = repository;
		this.behaviorProfileService = behaviorProfileService;
	}

	public MarketingCampaign createCampaign(CreateCampaignRequest request) {
		return repository.saveCampaign(request.name(), request.couponType(), request.amount(), request.threshold(),
				request.totalQuota(), request.targetEventTypes());
	}

	public List<MarketingCampaign> listCampaigns() {
		return repository.findAllCampaigns();
	}

	public MarketingCampaign getCampaign(long id) {
		return repository.findCampaign(id).orElseThrow(() -> new IllegalArgumentException("活动不存在: " + id));
	}

	public UserCoupon issueCoupon(TargetedIssueRequest request) {
		MarketingCampaign campaign = getCampaign(request.campaignId());
		String code = "CPN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
		return repository.issueCoupon(campaign.id(), request.userId(), code);
	}

	public List<UserCoupon> listCoupons(String userId) {
		return userId == null || userId.isBlank() ? repository.findAllCoupons() : repository.findCouponsByUserId(userId);
	}

	public UserCoupon useCoupon(long couponId) {
		if (!repository.useCoupon(couponId)) {
			throw new IllegalArgumentException("券不存在或不可使用: " + couponId);
		}
		return repository.findAllCoupons().stream().filter(c -> c.id() == couponId).findFirst()
				.orElseThrow(() -> new IllegalStateException("核销后查询失败"));
	}

	/**
	 * 判断用户是否符合活动的行为定向条件：活动配置了 targetEventTypes 时，
	 * 要求用户画像中这些事件类型的次数均大于 0；未配置则视为全量投放。
	 */
	public boolean matchesTargeting(String userId, MarketingCampaign campaign) {
		if (campaign.targetEventTypes() == null || campaign.targetEventTypes().isEmpty()) {
			return true;
		}
		Map<String, Object> profile = behaviorProfileService.profile(userId);
		if (profile == null) {
			return false;
		}
		Object countsObj = profile.get("eventCounts");
		if (!(countsObj instanceof Map<?, ?> counts)) {
			return false;
		}
		return campaign.targetEventTypes().stream()
				.allMatch(type -> toLong(counts.get(type)) > 0);
	}

	private static long toLong(Object value) {
		return value instanceof Number number ? number.longValue() : 0L;
	}

	public List<UserCoupon> targetedIssue(TargetedIssueRequest request) {
		MarketingCampaign campaign = getCampaign(request.campaignId());
		if (!matchesTargeting(request.userId(), campaign)) {
			throw new IllegalArgumentException("用户行为画像不满足活动定向条件: " + request.userId());
		}
		return List.of(issueCoupon(request));
	}

	public CouponStatus statusOf(long couponId) {
		return repository.findAllCoupons().stream().filter(c -> c.id() == couponId).map(UserCoupon::status)
				.findFirst().orElseThrow(() -> new IllegalArgumentException("券不存在: " + couponId));
	}

}