package com.pig4cloud.pig.behav.model;

import java.util.Map;

public record BehaviorProfile(String userId, long eventCount, Map<String, Long> eventCounts) {
}
