package com.pig4cloud.pig.member.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 积分变动请求：memberId 定位会员，points 必须为正数（加/扣共用）。 */
public record PointChangeRequest(@NotBlank String memberId, @NotNull @Min(1) Long points, String reason) {

}