package com.pig4cloud.pig.mkt.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 定向发券请求：按用户行为画像（BEHAV）向指定用户投放优惠券。
 */
public record TargetedIssueRequest(@NotBlank String userId, @NotNull Long campaignId) {
}