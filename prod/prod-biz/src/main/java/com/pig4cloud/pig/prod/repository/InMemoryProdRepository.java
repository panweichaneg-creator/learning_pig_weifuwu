package com.pig4cloud.pig.prod.repository;

import com.pig4cloud.pig.prod.model.Category;
import org.springframework.stereotype.Repository;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存仓储：商品 SPU、SKU 与三级分类。演示用，重启即清空。
 * SPU 编号生成规则：SPU + yyyyMMdd + 4 位流水号（如 SPU202612200001）。
 */
@Repository
public class InMemoryProdRepository {

	private static final DateTimeFormatter SPU_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

	private final AtomicLong productId = new AtomicLong();

	private final AtomicLong skuId = new AtomicLong();

	private final AtomicLong categoryId = new AtomicLong();

	/** 当天已生成的 SPU 流水号（进程内计数，重启归零）。 */
	private final AtomicLong spuSequence = new AtomicLong();

	private String spuDatePrefix = "";

	private final Map<Long, com.pig4cloud.pig.prod.model.Product> products = new ConcurrentHashMap<>();

	private final Map<Long, com.pig4cloud.pig.prod.model.ProductSku> skus = new ConcurrentHashMap<>();

	private final Map<Long, Category> categories = new ConcurrentHashMap<>();

	/** 生成下一个 SPU 编号：SPU+年月日+4位流水号。 */
	public synchronized String nextSpuCode() {
		String today = java.time.LocalDate.now().format(SPU_DATE);
		if (!today.equals(spuDatePrefix)) {
			spuDatePrefix = today;
			spuSequence.set(0);
		}
		return "SPU" + today + String.format("%04d", spuSequence.incrementAndGet());
	}

	public com.pig4cloud.pig.prod.model.Product insertProduct(String spuCode, String name, Long categoryId,
			java.math.BigDecimal price) {
		com.pig4cloud.pig.prod.model.Product product = new com.pig4cloud.pig.prod.model.Product(productId.incrementAndGet(),
				spuCode, name, categoryId,
				com.pig4cloud.pig.prod.model.ProductStatus.DRAFT, price, List.of(), java.time.Instant.now());
		products.put(product.getId(), product);
		return product;
	}

	public com.pig4cloud.pig.prod.model.Product saveProduct(com.pig4cloud.pig.prod.model.Product product) {
		products.put(product.getId(), product);
		return product;
	}

	public Optional<com.pig4cloud.pig.prod.model.Product> findProduct(long id) {
		return Optional.ofNullable(products.get(id));
	}

	public List<com.pig4cloud.pig.prod.model.Product> findAllProducts() {
		return products.values().stream().sorted(Comparator.comparingLong(com.pig4cloud.pig.prod.model.Product::getId))
				.toList();
	}

	public boolean existsName(String name) {
		String trimmed = name == null ? "" : name.trim();
		return products.values().stream().anyMatch(p -> p.getName() != null && p.getName().equals(trimmed));
	}

	public void deleteProduct(long id) {
		products.remove(id);
		skus.values().removeIf(sku -> sku.productId() == id);
	}

	public com.pig4cloud.pig.prod.model.ProductSku saveSku(com.pig4cloud.pig.prod.model.ProductSku sku) {
		skus.put(sku.id(), sku);
		return sku;
	}

	/** 用给定 SKU 列表整体替换某商品的 SKU（保存后回写）。 */
	public void replaceSkus(long productId, List<com.pig4cloud.pig.prod.model.ProductSku> newSkus) {
		this.skus.values().removeIf(sku -> sku.productId() == productId);
		for (com.pig4cloud.pig.prod.model.ProductSku sku : newSkus) {
			this.skus.put(sku.id(), sku);
		}
	}

	public long nextSkuId() {
		return skuId.incrementAndGet();
	}

	public List<com.pig4cloud.pig.prod.model.ProductSku> findSkusByProductId(long productId) {
		return skus.values().stream().filter(sku -> sku.productId() == productId)
				.sorted(Comparator.comparingLong(com.pig4cloud.pig.prod.model.ProductSku::id)).toList();
	}

	public Category saveCategory(Category category) {
		categories.put(category.id(), category);
		return category;
	}

	public long nextCategoryId() {
		return categoryId.incrementAndGet();
	}

	public Optional<Category> findCategory(long id) {
		return Optional.ofNullable(categories.get(id));
	}

	public List<Category> findAllCategories() {
		return categories.values().stream().sorted(Comparator.comparingLong(Category::id)).toList();
	}

	public List<Category> findChildren(long parentId) {
		return categories.values().stream().filter(c -> c.parentId() == parentId)
				.sorted(Comparator.comparingLong(Category::id)).toList();
	}

	public boolean existsCategoryName(long parentId, String name) {
		String trimmed = name == null ? "" : name.trim();
		return categories.values().stream()
				.anyMatch(c -> c.parentId() == parentId && c.name().equals(trimmed));
	}

	public void deleteCategory(long id) {
		categories.remove(id);
	}

}