package com.pig4cloud.pig.behav.service;

import com.pig4cloud.pig.behav.model.BehaviorEvent;
import com.pig4cloud.pig.behav.model.BehaviorProfile;
import com.pig4cloud.pig.behav.model.RecordBehaviorRequest;
import com.pig4cloud.pig.behav.repository.InMemoryBehaviorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class BehaviorService {

	private final InMemoryBehaviorRepository repository;

	public BehaviorService(InMemoryBehaviorRepository repository) {
		this.repository = repository;
	}

	public BehaviorEvent record(RecordBehaviorRequest request) {
		return repository.save(request.userId(), request.eventType(), request.targetId());
	}

	public List<BehaviorEvent> list(String userId) {
		return userId == null || userId.isBlank() ? repository.findAll() : repository.findByUserId(userId);
	}

	public BehaviorProfile profile(String userId) {
		List<BehaviorEvent> events = repository.findByUserId(userId);
		Map<String, Long> counts = events.stream()
			.collect(Collectors.groupingBy(BehaviorEvent::eventType, TreeMap::new, Collectors.counting()));
		return new BehaviorProfile(userId, events.size(), counts);
	}
}
