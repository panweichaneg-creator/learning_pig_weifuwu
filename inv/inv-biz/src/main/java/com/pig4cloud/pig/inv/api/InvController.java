package com.pig4cloud.pig.inv.api;

import com.pig4cloud.pig.inv.model.Inventory;
import com.pig4cloud.pig.inv.model.StockOperationRequest;
import com.pig4cloud.pig.inv.model.StockRecord;
import com.pig4cloud.pig.inv.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 库存接口：位于 /inv/**，供 ORDER（下单扣库存）、STORE（门店补货）等调用；
 * /demo/remote-prod-product 用于验证 INV→PROD Feign 链路。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 PROD/INV 子系统需求说明
@RestController
@Tag(name = "INV 库存管控", description = "出入库、锁定解锁、台账流水与低库存预警")
public class InvController {

	private final InventoryService inventoryService;

	public InvController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@PostMapping("/inv/stock/in")
	@Operation(summary = "入库（skuId 首次出现自动建档）")
	public Inventory stockIn(@Valid @RequestBody StockOperationRequest request) {
		return inventoryService.increase(request);
	}

	@PostMapping("/inv/stock/out")
	@Operation(summary = "出库（可用库存不足报错，扣减不得为负）")
	public Inventory stockOut(@Valid @RequestBody StockOperationRequest request) {
		return inventoryService.decrease(request);
	}

	@PostMapping("/inv/stock/lock")
	@Operation(summary = "锁定库存（下单预占，供 ORDER 调用）")
	public Inventory lock(@Valid @RequestBody StockOperationRequest request) {
		return inventoryService.lock(request);
	}

	@PostMapping("/inv/stock/unlock")
	@Operation(summary = "解锁库存（订单取消/超时释放）")
	public Inventory unlock(@Valid @RequestBody StockOperationRequest request) {
		return inventoryService.unlock(request);
	}

	@GetMapping("/inv/stock")
	@Operation(summary = "查询单条库存，按 skuId")
	public Inventory queryStock(@RequestParam long skuId) {
		return inventoryService.queryStock(skuId);
	}

	@GetMapping("/inv/records")
	@Operation(summary = "查询台账流水（按 skuId）")
	public List<StockRecord> listRecords(@RequestParam long skuId) {
		return inventoryService.listRecords(skuId);
	}

	@GetMapping("/inv/alerts")
	@Operation(summary = "低库存预警：可用库存 ≤ threshold，默认 10")
	public List<Inventory> alerts(@RequestParam(defaultValue = "10") long threshold) {
		return inventoryService.lowStock(threshold);
	}

	@GetMapping("/inv/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}

	@GetMapping("/demo/remote-prod-product/{id}")
	@Operation(summary = "Feign 连通性演示：查询 PROD 商品，不可达时返回降级标记")
	public Map<String, Object> remoteProdProduct(@PathVariable long id) {
		return inventoryService.remoteProductProbe(id);
	}

}