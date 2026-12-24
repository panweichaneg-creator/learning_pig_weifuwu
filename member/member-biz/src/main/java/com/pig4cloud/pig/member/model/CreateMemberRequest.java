package com.pig4cloud.pig.member.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 手动建档请求：userId 必填；初始等级固定 NORMAL，后续按累计消费自动升级。 */
public record CreateMemberRequest(@NotNull @Min(1) Long userId) {

}