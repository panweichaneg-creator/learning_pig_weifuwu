package com.pig4cloud.pig.behav.service;

import com.pig4cloud.pig.behav.model.BehaviorProfile;
import com.pig4cloud.pig.behav.model.RecordBehaviorRequest;
import com.pig4cloud.pig.behav.repository.InMemoryBehaviorRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BehaviorServiceTest {

	@Test
	void recordsEventsAndBuildsProfileCounts() {
		BehaviorService service = new BehaviorService(new InMemoryBehaviorRepository());
		service.record(new RecordBehaviorRequest("user-1", "VIEW", "product-1"));
		service.record(new RecordBehaviorRequest("user-1", "VIEW", "product-2"));
		service.record(new RecordBehaviorRequest("user-1", "SEARCH", "tea"));
		service.record(new RecordBehaviorRequest("user-2", "VIEW", "product-3"));

		BehaviorProfile profile = service.profile("user-1");

		assertEquals(3, profile.eventCount());
		assertEquals(2, profile.eventCounts().get("VIEW"));
		assertEquals(1, profile.eventCounts().get("SEARCH"));
		assertEquals(1, service.list("user-2").size());
	}
}
