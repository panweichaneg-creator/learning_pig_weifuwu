package com.pig4cloud.pig.mkt.service;

import com.pig4cloud.pig.mkt.client.RemoteBehaviorProfileService;
import com.pig4cloud.pig.mkt.model.CouponStatus;
import com.pig4cloud.pig.mkt.model.CreateCampaignRequest;
import com.pig4cloud.pig.mkt.model.MarketingCampaign;
import com.pig4cloud.pig.mkt.model.TargetedIssueRequest;
import com.pig4cloud.pig.mkt.model.UserCoupon;
import com.pig4cloud.pig.mkt.repository.InMemoryMarketingRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarketingServiceTest {

	private final InMemoryMarketingRepository repository = new InMemoryMarketingRepository();

	/** 用固定返回值的桩替代 Feign，避免测试依赖 BEHAV 服务。 */
	private RemoteBehaviorProfileService stubProfile(Map<String, Object> profile) {
		return new RemoteBehaviorProfileService() {
			@Override
			public Map<String, Object> profile(String userId) {
				return profile;
			}
		};
	}

	private MarketingService serviceWithProfile(Map<String, Object> profile) {
		return new MarketingService(repository, stubProfile(profile));
	}

	@Test
	void createsCampaignAndIssuesCoupon() {
		MarketingService service = serviceWithProfile(Map.of());

		MarketingCampaign campaign = service.createCampaign(
				new CreateCampaignRequest("加购转化券", "FULL_REDUCE", 10, 50, 100, Set.of("ADD_TO_CART")));
		assertEquals(1, campaign.id());

		UserCoupon coupon = service.issueCoupon(new TargetedIssueRequest("user-1", campaign.id()));
		assertEquals(CouponStatus.ISSUED, coupon.status());
		assertTrue(coupon.couponCode().startsWith("CPN-"));
		assertEquals(1, service.listCoupons("user-1").size());
	}

	@Test
	void targetedIssueRequiresMatchingBehaviorProfile() {
		MarketingService service = serviceWithProfile(Map.of("eventCounts", Map.of("ADD_TO_CART", 2)));

		MarketingCampaign campaign = service.createCampaign(
				new CreateCampaignRequest("加购券", "FULL_REDUCE", 10, 50, 100, Set.of("ADD_TO_CART")));
		List<UserCoupon> issued = service.targetedIssue(new TargetedIssueRequest("user-1", campaign.id()));
		assertEquals(1, issued.size());

		MarketingService emptyProfileService = serviceWithProfile(Map.of("eventCounts", Map.of()));
		assertThrows(IllegalArgumentException.class,
				() -> emptyProfileService.targetedIssue(new TargetedIssueRequest("user-2", campaign.id())));
	}

	@Test
	void campaignWithoutTargetEventTypesIssuesToAnyone() {
		MarketingService service = serviceWithProfile(Map.of());

		MarketingCampaign campaign = service.createCampaign(
				new CreateCampaignRequest("全量券", "DISCOUNT", 20, 0, 50, Set.of()));
		assertEquals(1, service.targetedIssue(new TargetedIssueRequest("user-9", campaign.id())).size());
	}

	@Test
	void useCouponMarksItUsedAndRejectsReuse() {
		MarketingService service = serviceWithProfile(Map.of());

		MarketingCampaign campaign = service.createCampaign(
				new CreateCampaignRequest("满减券", "FULL_REDUCE", 10, 50, 100, Set.of()));
		UserCoupon coupon = service.issueCoupon(new TargetedIssueRequest("user-1", campaign.id()));

		assertEquals(CouponStatus.USED, service.useCoupon(coupon.id()).status());
		assertThrows(IllegalArgumentException.class, () -> service.useCoupon(coupon.id()));
		assertFalse(service.listCoupons("user-1").isEmpty());
	}

	@Test
	void missingCampaignThrows() {
		MarketingService service = serviceWithProfile(Map.of());
		assertThrows(IllegalArgumentException.class, () -> service.getCampaign(999));
	}

}