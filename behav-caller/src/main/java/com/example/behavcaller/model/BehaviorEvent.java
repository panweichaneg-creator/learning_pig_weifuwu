package com.example.behavcaller.model;

import java.time.Instant;

public record BehaviorEvent(long id, String userId, String eventType, String targetId, Instant createdAt) {
}
