package com.pig4cloud.pig.scm.api;

import com.pig4cloud.pig.scm.model.CreatePurchaseOrderRequest;
import com.pig4cloud.pig.scm.model.CreateSupplierRequest;
import com.pig4cloud.pig.scm.model.PurchaseOrder;
import com.pig4cloud.pig.scm.model.PurchaseOrderItem;
import com.pig4cloud.pig.scm.model.PurchaseOrderStatus;
import com.pig4cloud.pig.scm.model.ReceiptRecord;
import com.pig4cloud.pig.scm.model.Supplier;
import com.pig4cloud.pig.scm.service.ScmService;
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

/**
 * SCM 供应链 REST 接口：/scm/**，另有 /demo/remote-store/** 用于 Feign 连通性验证。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
@RestController
@Tag(name = "供应链", description = "供应商管理、采购单审批/收货/取消")
public class ScmController {

	private final ScmService scmService;

	public ScmController(ScmService scmService) {
		this.scmService = scmService;
	}

	@PostMapping("/scm/suppliers")
	@Operation(summary = "创建供应商")
	public Supplier createSupplier(@Valid @RequestBody CreateSupplierRequest request) {
		return scmService.createSupplier(request);
	}

	@GetMapping("/scm/suppliers")
	@Operation(summary = "查询全部供应商")
	public List<Supplier> listSuppliers() {
		return scmService.listSuppliers();
	}

	@GetMapping("/scm/suppliers/{id}")
	@Operation(summary = "查询供应商详情")
	public Supplier getSupplier(@PathVariable long id) {
		return scmService.getSupplier(id);
	}

	@PostMapping("/scm/purchase-orders")
	@Operation(summary = "创建采购单（校验供应商与明细，初始状态 PENDING）")
	public PurchaseOrder createPurchaseOrder(@Valid @RequestBody CreatePurchaseOrderRequest request) {
		return scmService.createPurchaseOrder(request);
	}

	@GetMapping("/scm/purchase-orders")
	@Operation(summary = "查询采购单，可按 supplierId / status 过滤")
	public List<PurchaseOrder> listPurchaseOrders(@RequestParam(required = false) Long supplierId,
			@RequestParam(required = false) PurchaseOrderStatus status) {
		return scmService.listPurchaseOrders(supplierId, status);
	}

	@GetMapping("/scm/purchase-orders/{id}")
	@Operation(summary = "查询采购单详情（含明细行）")
	public PurchaseOrderDetail getPurchaseOrder(@PathVariable long id) {
		PurchaseOrder po = scmService.getPurchaseOrder(id);
		return new PurchaseOrderDetail(po, scmService.listItems(id));
	}

	@PostMapping("/scm/purchase-orders/{id}/approve")
	@Operation(summary = "审批采购单（仅 PENDING）")
	public PurchaseOrder approve(@PathVariable long id) {
		return scmService.approve(id);
	}

	@PostMapping("/scm/purchase-orders/{id}/receive")
	@Operation(summary = "收货验收（仅 APPROVED，生成验收记录并模拟通知 INV 入库）")
	public ReceiptRecord receive(@PathVariable long id, @RequestParam String operator) {
		return scmService.receive(id, operator);
	}

	@PostMapping("/scm/purchase-orders/{id}/cancel")
	@Operation(summary = "取消采购单（仅 PENDING）")
	public PurchaseOrder cancel(@PathVariable long id) {
		return scmService.cancel(id);
	}

	@GetMapping("/scm/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}

	@GetMapping("/demo/remote-store/{id}")
	@Operation(summary = "通过 Feign 查询 STORE 门店（连通性验证，客户端不可用时降级返回）")
	public Object remoteStore(@PathVariable long id) {
		return scmService.remoteStore(id);
	}

	/** 采购单详情视图：单据 + 明细行。 */
	public record PurchaseOrderDetail(PurchaseOrder order, List<PurchaseOrderItem> items) {

	}

}
