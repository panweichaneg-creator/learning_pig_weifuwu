package com.pig4cloud.pig.scm.service;

import com.pig4cloud.pig.scm.client.RemoteProdProductService;
import com.pig4cloud.pig.scm.client.RemoteStoreService;
import com.pig4cloud.pig.scm.model.CreatePurchaseOrderRequest;
import com.pig4cloud.pig.scm.model.CreateSupplierRequest;
import com.pig4cloud.pig.scm.model.PurchaseOrder;
import com.pig4cloud.pig.scm.model.PurchaseOrderItem;
import com.pig4cloud.pig.scm.model.PurchaseOrderStatus;
import com.pig4cloud.pig.scm.model.ReceiptRecord;
import com.pig4cloud.pig.scm.model.Supplier;
import com.pig4cloud.pig.scm.repository.InMemoryScmRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 供应链服务：供应商 CRUD、采购单创建/审批/收货/取消。
 * 状态机：PENDING →(approve)→ APPROVED →(receive)→ RECEIVED；PENDING →(cancel)→ CANCELLED，其余流转非法。
 * Feign 客户端（STORE/PROD）通过 ObjectProvider 可选注入：未启用注册中心或对方服务不在线时降级为 null，不影响本地流程。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
@Service
public class ScmService {

	private final InMemoryScmRepository repository;

	private final RemoteStoreService remoteStoreService;

	private final RemoteProdProductService remoteProdProductService;

	public ScmService(InMemoryScmRepository repository, ObjectProvider<RemoteStoreService> remoteStoreServiceProvider,
			ObjectProvider<RemoteProdProductService> remoteProdProductServiceProvider) {
		this.repository = repository;
		this.remoteStoreService = remoteStoreServiceProvider.getIfAvailable();
		this.remoteProdProductService = remoteProdProductServiceProvider.getIfAvailable();
	}

	public Supplier createSupplier(CreateSupplierRequest request) {
		if (repository.supplierCodeExists(request.supplierCode())) {
			throw new IllegalArgumentException("供应商编码已存在: " + request.supplierCode());
		}
		return repository.saveSupplier(request);
	}

	public List<Supplier> listSuppliers() {
		return repository.findAllSuppliers();
	}

	public Supplier getSupplier(long id) {
		return repository.findSupplier(id).orElseThrow(() -> new IllegalArgumentException("供应商不存在: " + id));
	}

	/**
	 * 创建采购单：校验供应商存在（本地必查；若 Feign 可用可扩展远端校验），明细非空，
	 * 汇总 totalAmount = Σ(quantity × unitPrice)，初始状态 PENDING。
	 */
	public PurchaseOrder createPurchaseOrder(CreatePurchaseOrderRequest request) {
		getSupplier(request.supplierId());
		if (request.items() == null || request.items().isEmpty()) {
			throw new IllegalArgumentException("采购单明细不能为空");
		}
		long total = 0;
		for (CreatePurchaseOrderRequest.Item item : request.items()) {
			total += (long) item.quantity() * item.unitPrice();
		}
		return repository.savePurchaseOrder(request.supplierId(), repository.nextPoNo(), total, request.items());
	}

	public PurchaseOrder getPurchaseOrder(long id) {
		return repository.findPurchaseOrder(id).orElseThrow(() -> new IllegalArgumentException("采购单不存在: " + id));
	}

	public List<PurchaseOrder> listPurchaseOrders(Long supplierId, PurchaseOrderStatus status) {
		return repository.findPurchaseOrders(supplierId, status);
	}

	public List<PurchaseOrderItem> listItems(long poId) {
		getPurchaseOrder(poId);
		return repository.findItemsByPo(poId);
	}

	/** 审批：仅 PENDING → APPROVED。 */
	public PurchaseOrder approve(long poId) {
		PurchaseOrder po = getPurchaseOrder(poId);
		requireStatus(po, PurchaseOrderStatus.PENDING, "审批");
		return repository.updateStatus(poId, PurchaseOrderStatus.APPROVED);
	}

	/**
	 * 收货验收：仅 APPROVED → RECEIVED，生成 ReceiptRecord；
	 * Feign 可用时模拟通知 INV 入库（当前为日志占位，接口契约与组员B对齐后启用）。
	 */
	public ReceiptRecord receive(long poId, String operator) {
		PurchaseOrder po = getPurchaseOrder(poId);
		requireStatus(po, PurchaseOrderStatus.APPROVED, "收货");
		if (operator == null || operator.isBlank()) {
			throw new IllegalArgumentException("验收人不能为空");
		}
		notifyInvIfAvailable(po);
		repository.markReceived(poId);
		return repository.saveReceipt(poId, operator);
	}

	/** 取消：仅 PENDING 可取消。 */
	public PurchaseOrder cancel(long poId) {
		PurchaseOrder po = getPurchaseOrder(poId);
		requireStatus(po, PurchaseOrderStatus.PENDING, "取消");
		return repository.updateStatus(poId, PurchaseOrderStatus.CANCELLED);
	}

	/** Feign 连通性演示：查询 STORE 门店；客户端不可用时返回降级提示而非报错。 */
	public Object remoteStore(long storeId) {
		if (remoteStoreService == null) {
			return java.util.Map.of("degraded", true, "message", "STORE 服务未配置或不可用（Feign 降级）");
		}
		return remoteStoreService.getStore(storeId);
	}

	private void requireStatus(PurchaseOrder po, PurchaseOrderStatus expected, String action) {
		if (po.status() != expected) {
			throw new IllegalStateException("采购单当前状态 " + po.status() + "，不允许" + action + ": " + po.poNo());
		}
	}

	private void notifyInvIfAvailable(PurchaseOrder po) {
		// 模拟入库到 INV：INV 接口（组员B）尚未提供客户端，此处仅记录待办；
		// 契约确认后新增 RemoteInvReceiptService 并在此调用。
		repository.findItemsByPo(po.id()).forEach(item -> System.out.printf(
				"[SCM] 采购入库(模拟): poNo=%s skuId=%d quantity=%d -> INV(待接入)%n", po.poNo(), item.skuId(), item.quantity()));
	}

}
