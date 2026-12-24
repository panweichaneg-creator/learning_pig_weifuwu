package com.pig4cloud.pig.store.api;

import com.pig4cloud.pig.store.model.AdjustStockRequest;
import com.pig4cloud.pig.store.model.CreateStoreRequest;
import com.pig4cloud.pig.store.model.RecordShiftRequest;
import com.pig4cloud.pig.store.model.ShiftRecord;
import com.pig4cloud.pig.store.model.Store;
import com.pig4cloud.pig.store.model.StoreStatus;
import com.pig4cloud.pig.store.model.StoreStockItem;
import com.pig4cloud.pig.store.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * STORE 门店运营 REST 接口：/store/**。供 SCM（采购到货门店校验）与 BI（经营数据读取）调用。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
@RestController
@RequestMapping("/store")
@Tag(name = "门店运营", description = "门店档案、开关业状态、交接班记录与门店库存")
public class StoreController {

	private final StoreService storeService;

	public StoreController(StoreService storeService) {
		this.storeService = storeService;
	}

	@PostMapping("/stores")
	@Operation(summary = "创建门店")
	public Store createStore(@Valid @RequestBody CreateStoreRequest request) {
		return storeService.createStore(request);
	}

	@GetMapping("/stores")
	@Operation(summary = "查询门店列表，keyword 匹配编码/名称/店长")
	public List<Store> listStores(@RequestParam(required = false) String keyword) {
		return storeService.listStores(keyword);
	}

	@GetMapping("/stores/{id}")
	@Operation(summary = "查询门店详情（SCM 采购到货校验使用）")
	public Store getStore(@PathVariable long id) {
		return storeService.getStore(id);
	}

	@PutMapping("/stores/{id}/status")
	@Operation(summary = "切换营业状态 OPEN/CLOSED，已停业不能重复停业")
	public Store changeStatus(@PathVariable long id, @RequestParam StoreStatus status) {
		return storeService.changeStatus(id, status);
	}

	@PostMapping("/stores/{id}/shifts")
	@Operation(summary = "记录开班/交班现金（仅营业中门店）")
	public ShiftRecord recordShift(@PathVariable long id, @Valid @RequestBody RecordShiftRequest request) {
		return storeService.recordShift(id, request);
	}

	@GetMapping("/stores/{id}/shifts")
	@Operation(summary = "查询门店交接班历史")
	public List<ShiftRecord> listShifts(@PathVariable long id) {
		return storeService.listShifts(id);
	}

	@GetMapping("/stock")
	@Operation(summary = "查询门店库存，按 storeId 过滤")
	public List<StoreStockItem> listStock(@RequestParam long storeId) {
		return storeService.listStock(storeId);
	}

	@PutMapping("/stock/adjust")
	@Operation(summary = "调整门店库存（delta 正入负出，调整后不得为负）")
	public StoreStockItem adjustStock(@Valid @RequestBody AdjustStockRequest request) {
		return storeService.adjustStock(request);
	}

	@GetMapping("/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}

}
