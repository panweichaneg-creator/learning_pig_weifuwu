package com.pig4cloud.pig.store.service;

import com.pig4cloud.pig.store.model.AdjustStockRequest;
import com.pig4cloud.pig.store.model.CreateStoreRequest;
import com.pig4cloud.pig.store.model.RecordShiftRequest;
import com.pig4cloud.pig.store.model.ShiftRecord;
import com.pig4cloud.pig.store.model.ShiftType;
import com.pig4cloud.pig.store.model.Store;
import com.pig4cloud.pig.store.model.StoreStatus;
import com.pig4cloud.pig.store.model.StoreStockItem;
import com.pig4cloud.pig.store.repository.InMemoryStoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * StoreService 单元测试：不启动 Spring 上下文，直接 new service + repo。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
class StoreServiceTest {

	private InMemoryStoreRepository repository;

	private StoreService service;

	@BeforeEach
	void setUp() {
		repository = new InMemoryStoreRepository();
		service = new StoreService(repository);
	}

	@Test
	void presetsTwoDemoStoresAndSupportsCrud() {
		List<Store> presets = service.listStores(null);
		assertEquals(2, presets.size());
		assertTrue(presets.stream().anyMatch(s -> "ST001".equals(s.storeCode())));

		Store created = service.createStore(new CreateStoreRequest("ST003", "校园便利三店", "学府路 9 号", "张店长"));
		assertEquals(3, created.id());
		assertEquals(StoreStatus.OPEN, created.status());
		assertEquals(3, service.listStores(null).size());

		Store fetched = service.getStore(created.id());
		assertEquals("张店长", fetched.manager());
	}

	@Test
	void duplicateStoreCodeRejected() {
		assertThrows(IllegalArgumentException.class,
				() -> service.createStore(new CreateStoreRequest("ST001", "重复编码店", "地址", "某人")));
	}

	@Test
	void keywordSearchMatchesNameAndCode() {
		service.createStore(new CreateStoreRequest("ST100", "高新园区店", "科技路 5 号", "赵店长"));
		assertEquals(1, service.listStores("高新").size());
		assertEquals(1, service.listStores("st100").size());
		assertEquals(3, service.listStores(null).size());
	}

	@Test
	void closedStoreCannotBeClosedAgain() {
		Store store = service.createStore(new CreateStoreRequest("ST010", "测试店A", "地址", "店长A"));
		service.changeStatus(store.id(), StoreStatus.CLOSED);
		assertThrows(IllegalStateException.class, () -> service.changeStatus(store.id(), StoreStatus.CLOSED));

		// 停业后可以重新开业（反向切换不受限）
		assertEquals(StoreStatus.OPEN, service.changeStatus(store.id(), StoreStatus.OPEN).status());
	}

	@Test
	void shiftRecordsCountedPerStore() {
		Store store = service.createStore(new CreateStoreRequest("ST020", "测试店B", "地址", "店长B"));
		service.recordShift(store.id(), new RecordShiftRequest(ShiftType.OPEN_SHIFT, "店员甲", 500L));
		service.recordShift(store.id(), new RecordShiftRequest(ShiftType.CLOSE_SHIFT, "店员乙", 3200L));

		List<ShiftRecord> history = service.listShifts(store.id());
		assertEquals(2, history.size());
		assertEquals(ShiftType.OPEN_SHIFT, history.get(0).type());
		assertEquals(500, history.get(0).amount());
		assertEquals(3200, history.get(1).amount());

		// 其他门店没有记录
		Store other = service.createStore(new CreateStoreRequest("ST021", "测试店C", "地址", "店长C"));
		assertTrue(service.listShifts(other.id()).isEmpty());
	}

	@Test
	void closedStoreCannotRecordShift() {
		Store store = service.createStore(new CreateStoreRequest("ST030", "测试店D", "地址", "店长D"));
		service.changeStatus(store.id(), StoreStatus.CLOSED);
		assertThrows(IllegalStateException.class,
				() -> service.recordShift(store.id(), new RecordShiftRequest(ShiftType.OPEN_SHIFT, "店员", 100L)));
	}

	@Test
	void stockAdjustRejectsNegativeResult() {
		Store store = service.createStore(new CreateStoreRequest("ST040", "库存店", "地址", "店长E"));

		StoreStockItem added = service.adjustStock(new AdjustStockRequest(store.id(), 9001L, 10L));
		assertEquals(10, added.quantity());

		service.adjustStock(new AdjustStockRequest(store.id(), 9001L, -4L));
		assertEquals(6, repository.findStockItem(store.id(), 9001L).orElseThrow().quantity());

		// 出库量超过现存库存必须拒绝
		assertThrows(IllegalArgumentException.class,
				() -> service.adjustStock(new AdjustStockRequest(store.id(), 9001L, -7L)));
		assertEquals(6, repository.findStockItem(store.id(), 9001L).orElseThrow().quantity());
	}

	@Test
	void missingStoreThrows() {
		assertThrows(IllegalArgumentException.class, () -> service.getStore(999));
	}

}
