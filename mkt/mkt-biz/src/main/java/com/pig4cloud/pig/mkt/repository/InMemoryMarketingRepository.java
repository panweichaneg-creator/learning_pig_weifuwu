package com.pig4cloud.pig.mkt.repository;

import com.pig4cloud.pig.mkt.model.CouponStatus;
import com.pig4cloud.pig.mkt.model.MarketingCampaign;
import com.pig4cloud.pig.mkt.model.UserCoupon;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存仓储：营销活动与用户优惠券。演示用，重启即清空。
 */
@Repository
public class InMemoryMarketingRepository {

	private final AtomicLong campaignId = new AtomicLong();

	private final AtomicLong couponId = new AtomicLong();

	private final Map<Long, MarketingCampaign> campaigns = new ConcurrentHashMap<>();

	private final ConcurrentLinkedDeque<UserCoupon> coupons = new ConcurrentLinkedDeque<>();

	public MarketingCampaign saveCampaign(String name, String couponType, long amount, long threshold, long totalQuota,
			java.util.Set<String> targetEventTypes) {
		MarketingCampaign campaign = new MarketingCampaign(campaignId.incrementAndGet(), name, couponType, amount,
				threshold, totalQuota, targetEventTypes == null ? java.util.Set.of() : java.util.Set.copyOf(targetEventTypes),
				Instant.now());
		campaigns.put(campaign.id(), campaign);
		return campaign;
	}

	public List<MarketingCampaign> findAllCampaigns() {
		return campaigns.values().stream().sorted(java.util.Comparator.comparingLong(MarketingCampaign::id)).toList();
	}

	public Optional<MarketingCampaign> findCampaign(long id) {
		return Optional.ofNullable(campaigns.get(id));
	}

	public UserCoupon issueCoupon(long campaignId, String userId, String couponCode) {
		UserCoupon coupon = new UserCoupon(couponId.incrementAndGet(), campaignId, userId, couponCode, CouponStatus.ISSUED,
				Instant.now());
		coupons.addFirst(coupon);
		return coupon;
	}

	public List<UserCoupon> findCouponsByUserId(String userId) {
		return coupons.stream().filter(coupon -> coupon.userId().equals(userId)).toList();
	}

	public List<UserCoupon> findAllCoupons() {
		return List.copyOf(coupons);
	}

	public boolean useCoupon(long couponId) {
		for (UserCoupon coupon : coupons) {
			if (coupon.id() == couponId && coupon.status() == CouponStatus.ISSUED) {
				coupons.remove(coupon);
				coupons.addFirst(
						new UserCoupon(coupon.id(), coupon.campaignId(), coupon.userId(), coupon.couponCode(),
								CouponStatus.USED, coupon.issuedAt()));
				return true;
			}
		}
		return false;
	}

}