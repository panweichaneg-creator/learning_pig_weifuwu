package com.pig4cloud.pig.behav.model;

import jakarta.validation.constraints.NotBlank;

public record RecordBehaviorRequest(@NotBlank String userId, @NotBlank String eventType, @NotBlank String targetId) {
}
