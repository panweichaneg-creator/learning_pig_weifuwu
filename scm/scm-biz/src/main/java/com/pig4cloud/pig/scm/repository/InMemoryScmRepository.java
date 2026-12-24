package com.pig4cloud.pig.scm.repository;

import com.pig4cloud.pig.scm.model.CreatePurchaseOrderRequest;
import com.pig4cloud.pig.scm.model.CreateSupplierRequest;
import com.pig4cloud.pig.scm.model.PurchaseOrder;
import com.pig4cloud.pig.scm.model.PurchaseOrderItem;
import com.pig4cloud.pig.scm.model.PurchaseOrderStatus;
import com.pig4cloud.pig.scm.model.ReceiptRecord;
import com.pig4cloud.pig.scm.model.Supplier;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存仓储：供应商、采购单、明细与收货记录。演示用，重启即清空。
 * PO 编号规则：PO + yyyyMMdd + 4 位当日流水（如 PO202612200001）。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 SCM 子系统需求说明
@Repository
public class InMemoryScmRepository {

	private static final DateTimeFormatter PO_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

	private final AtomicLong supplierId = new AtomicLong();

	private final AtomicLong poId = new AtomicLong();

	private final AtomicLong poItemId = new AtomicLong();

	private final AtomicLong receiptId = new AtomicLong();

	private final AtomicLong dailyPoSequence = new AtomicLong();

	private final Map<Long, Supplier> suppliers = new ConcurrentHashMap<>();

	private final Map<String, Long> supplierCodeIndex = new ConcurrentHashMap<>();

	private final Map<Long, PurchaseOrder> purchaseOrders = new ConcurrentHashMap<>();

	private final List<PurchaseOrderItem> poItems = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

	private final List<ReceiptRecord> receipts = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

	public Supplier saveSupplier(CreateSupplierRequest request) {
		Supplier supplier = new Supplier(supplierId.incrementAndGet(), request.supplierCode(), request.name(),
				request.contact(), request.phone());
		suppliers.put(supplier.id(), supplier);
		supplierCodeIndex.put(supplier.supplierCode(), supplier.id());
		return supplier;
	}

	public List<Supplier> findAllSuppliers() {
		return suppliers.values().stream().sorted(Comparator.comparingLong(Supplier::id)).toList();
	}

	public Optional<Supplier> findSupplier(long id) {
		return Optional.ofNullable(suppliers.get(id));
	}

	public boolean supplierCodeExists(String code) {
		return supplierCodeIndex.containsKey(code);
	}

	/** 生成下一个 PO 编号：PO+yyyyMMdd+4位流水。 */
	public String nextPoNo() {
		long seq = dailyPoSequence.incrementAndGet();
		return "PO" + LocalDate.now().format(PO_DATE) + String.format("%04d", seq);
	}

	public PurchaseOrder savePurchaseOrder(long supplierId, String poNo, long totalAmount,
			List<CreatePurchaseOrderRequest.Item> items) {
		PurchaseOrder po = new PurchaseOrder(poId.incrementAndGet(), poNo, supplierId, PurchaseOrderStatus.PENDING,
				totalAmount, Instant.now());
		purchaseOrders.put(po.id(), po);
		for (CreatePurchaseOrderRequest.Item item : items) {
			poItems.add(new PurchaseOrderItem(poItemId.incrementAndGet(), po.id(), item.skuId(), item.productName(),
					item.quantity(), item.unitPrice()));
		}
		return po;
	}

	public Optional<PurchaseOrder> findPurchaseOrder(long id) {
		return Optional.ofNullable(purchaseOrders.get(id));
	}

	public PurchaseOrder updateStatus(long id, PurchaseOrderStatus status) {
		PurchaseOrder po = purchaseOrders.get(id);
		if (po != null) {
			PurchaseOrder updated = po.withStatus(status);
			purchaseOrders.put(id, updated);
			return updated;
		}
		return null;
	}

	public List<PurchaseOrder> findPurchaseOrders(Long supplierId, PurchaseOrderStatus status) {
		return purchaseOrders.values().stream()
				.filter(po -> supplierId == null || po.supplierId() == supplierId)
				.filter(po -> status == null || po.status() == status)
				.sorted(Comparator.comparingLong(PurchaseOrder::id)).toList();
	}

	public List<PurchaseOrderItem> findItemsByPo(long poId) {
		return poItems.stream().filter(item -> item.poId() == poId).sorted(Comparator.comparingLong(PurchaseOrderItem::id))
				.toList();
	}

	public ReceiptRecord saveReceipt(long poId, String operator) {
		ReceiptRecord receipt = new ReceiptRecord(receiptId.incrementAndGet(), poId, Instant.now(), operator);
		receipts.add(receipt);
		return receipt;
	}

	/** 收货验收时同步把采购单置为 RECEIVED。 */
	public void markReceived(long poId) {
		updateStatus(poId, PurchaseOrderStatus.RECEIVED);
	}

	public List<ReceiptRecord> findReceiptsByPo(long poId) {
		return receipts.stream().filter(r -> r.poId() == poId).toList();
	}

}
