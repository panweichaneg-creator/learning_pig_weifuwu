package com.pig4cloud.pig.behav.repository;

import com.pig4cloud.pig.behav.model.BehaviorEvent;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBehaviorRepository {

	private final AtomicLong nextId = new AtomicLong();

	private final ConcurrentLinkedDeque<BehaviorEvent> events = new ConcurrentLinkedDeque<>();

	public BehaviorEvent save(String userId, String eventType, String targetId) {
		BehaviorEvent event = new BehaviorEvent(nextId.incrementAndGet(), userId, eventType, targetId, Instant.now());
		events.addFirst(event);
		return event;
	}

	public List<BehaviorEvent> findAll() {
		return List.copyOf(events);
	}

	public List<BehaviorEvent> findByUserId(String userId) {
		return events.stream().filter(event -> event.userId().equals(userId)).toList();
	}
}
