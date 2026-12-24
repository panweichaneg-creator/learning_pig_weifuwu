package com.pig4cloud.pig.prod.service;

import com.pig4cloud.pig.prod.client.RemoteInvStockService;
import com.pig4cloud.pig.prod.model.BusinessException;
import com.pig4cloud.pig.prod.model.CreateProductRequest;
import com.pig4cloud.pig.prod.model.PageResult;
import com.pig4cloud.pig.prod.model.Product;
import com.pig4cloud.pig.prod.model.ProductSku;
import com.pig4cloud.pig.prod.model.ProductStatus;
import com.pig4cloud.pig.prod.repository.InMemoryProdRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 商品核心服务：SPU/SKU 批量保存、状态机流转（DRAFT→PUBLISHED→OFF_SHELF）与分页查询。
 * 上架要求至少一个 SKU 且库存>0；库存数据来自 INV（Feign 可选注入，
 * ObjectProvider 为 null / 调用失败时跳过库存校验并在 README 注明该降级边界）。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 PROD/INV 子系统需求说明
@Service
public class ProductService {

	private final InMemoryProdRepository repository;

	/** INV Feign 客户端可能不存在（未启用/不可达），用 ObjectProvider 延迟获取，允许 null 降级。 */
	private final ObjectProvider<RemoteInvStockService> invStockProvider;

	public ProductService(InMemoryProdRepository repository, ObjectProvider<RemoteInvStockService> invStockProvider) {
		this.repository = repository;
		this.invStockProvider = invStockProvider;
	}

	/** 新增商品：名称非空且 2-100、不重复；SPU 编号自动生成；状态默认 DRAFT。 */
	public Product createProduct(CreateProductRequest request) {
		String name = request.name().trim();
		if (name.length() < 2 || name.length() > 100) {
			throw new BusinessException("商品名称长度需在 2-100 之间: " + name);
		}
		if (repository.existsName(name)) {
			throw new BusinessException("商品名称已存在: " + name);
		}
		String spuCode = repository.nextSpuCode();
		Product product = repository.insertProduct(spuCode, name, request.categoryId(), request.price());
		saveSkus(product, request.skus());
		return product;
	}

	private void saveSkus(Product product, List<CreateProductRequest.SkuItem> items) {
		if (items == null || items.isEmpty()) {
			return;
		}
		List<ProductSku> skus = new ArrayList<>();
		int seq = 1;
		for (CreateProductRequest.SkuItem item : items) {
			String skuCode = item.skuCode() == null || item.skuCode().isBlank()
					? product.getSpuCode() + "-" + String.format("%03d", seq)
					: item.skuCode().trim();
			BigDecimal skuPrice = item.price() == null ? product.getPrice() : item.price();
			skus.add(repository.saveSku(new ProductSku(repository.nextSkuId(), product.getId(), skuCode, item.spec().trim(),
					skuPrice, 0L)));
			seq++;
		}
		product.setSkus(skus);
		repository.replaceSkus(product.getId(), skus);
	}

	public Product getProduct(long id) {
		return repository.findProduct(id).orElseThrow(() -> new BusinessException("商品不存在: " + id));
	}

	/** 修改商品信息：仅名称/分类/价格可改，状态只能走状态机接口。 */
	public Product updateProduct(long id, CreateProductRequest request) {
		Product product = getProduct(id);
		String name = request.name().trim();
		if (name.length() < 2 || name.length() > 100) {
			throw new BusinessException("商品名称长度需在 2-100 之间: " + name);
		}
		boolean nameTaken = repository.findAllProducts().stream()
				.anyMatch(p -> p.getId() != id && name.equals(p.getName()));
		if (nameTaken) {
			throw new BusinessException("商品名称已存在: " + name);
		}
		product.setName(name);
		product.setCategoryId(request.categoryId());
		if (request.price() != null) {
			product.setPrice(request.price());
		}
		return product;
	}

	/** 删除商品：仅 DRAFT 状态可删。 */
	public void deleteProduct(long id) {
		Product product = getProduct(id);
		if (product.getStatus() != ProductStatus.DRAFT) {
			throw new BusinessException("仅草稿状态的商品可删除，当前状态: " + product.getStatus().getLabel());
		}
		repository.deleteProduct(id);
	}

	/** 上架：DRAFT → PUBLISHED。要求至少一个 SKU 且库存>0（库存查 INV，降级时跳过）。 */
	public Product publish(long id) {
		Product product = getProduct(id);
		assertTransition(product.getStatus(), ProductStatus.PUBLISHED, "上架");
		List<ProductSku> skus = repository.findSkusByProductId(id);
		if (skus.isEmpty()) {
			throw new BusinessException("商品没有 SKU，不能上架: " + id);
		}
		assertStockAvailable(skus);
		product.setStatus(ProductStatus.PUBLISHED);
		return product;
	}

	/** 下架：PUBLISHED → OFF_SHELF。已下架不能再下架。 */
	public Product offShelf(long id) {
		Product product = getProduct(id);
		assertTransition(product.getStatus(), ProductStatus.OFF_SHELF, "下架");
		product.setStatus(ProductStatus.OFF_SHELF);
		return product;
	}

	/** 状态机校验：DRAFT→PUBLISHED→OFF_SHELF，其余流转抛 BusinessException。 */
	private void assertTransition(ProductStatus current, ProductStatus target, String action) {
		boolean allowed = switch (target) {
			case PUBLISHED -> current == ProductStatus.DRAFT;
			case OFF_SHELF -> current == ProductStatus.PUBLISHED;
			case DRAFT -> false;
		};
		if (!allowed) {
			throw new BusinessException("非法状态流转: " + action + " 不允许从 " + current.getLabel() + " 到 "
					+ target.getLabel());
		}
	}

	/** 上架库存校验：所有 SKU 可用库存（quantity-lockedQuantity）之和需 >0。INV 不可达时跳过。 */
	private void assertStockAvailable(List<ProductSku> skus) {
		RemoteInvStockService inv = invStockProvider == null ? null : invStockProvider.getIfAvailable();
		if (inv == null) {
			return;
		}
		try {
			for (ProductSku sku : skus) {
				Map<String, Object> stock = inv.queryStock(sku.id());
				if (stock != null && toLong(stock.get("availableQuantity")) <= 0) {
					throw new BusinessException("SKU 库存不足，不能上架: " + sku.skuCode());
				}
			}
		}
		catch (BusinessException e) {
			throw e;
		}
		catch (RuntimeException e) {
			// INV 不可达：降级跳过库存校验（课程演示边界，见 README）
		}
	}

	private static long toLong(Object value) {
		return value instanceof Number number ? number.longValue() : 0L;
	}

	/** 分页查询：名称关键字 + 分类 + 价格区间，页码从 1 开始。 */
	public PageResult<Product> query(String keyword, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, int page,
			int size) {
		if (page < 1) {
			page = 1;
		}
		if (size < 1 || size > 200) {
			size = 20;
		}
		List<Product> filtered = repository.findAllProducts().stream()
				.filter(p -> keyword == null || keyword.isBlank()
						|| (p.getName() != null && p.getName().contains(keyword.trim())))
				.filter(p -> categoryId == null || categoryId.equals(p.getCategoryId()))
				.filter(p -> minPrice == null || (p.getPrice() != null && p.getPrice().compareTo(minPrice) >= 0))
				.filter(p -> maxPrice == null || (p.getPrice() != null && p.getPrice().compareTo(maxPrice) <= 0))
				.sorted(Comparator.comparingLong(Product::getId)).toList();
		int from = Math.min((page - 1) * size, filtered.size());
		int to = Math.min(from + size, filtered.size());
		return new PageResult<>(filtered.subList(from, to), filtered.size(), page, size);
	}

}