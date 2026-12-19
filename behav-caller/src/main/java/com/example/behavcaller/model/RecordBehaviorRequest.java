package com.example.behavcaller.model;

import jakarta.validation.constraints.NotBlank;

public record RecordBehaviorRequest(@NotBlank String userId, @NotBlank String eventType, @NotBlank String targetId) {
}
