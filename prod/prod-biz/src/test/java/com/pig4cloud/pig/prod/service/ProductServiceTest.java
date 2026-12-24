package com.pig4cloud.pig.prod.service;

import com.pig4cloud.pig.prod.model.BusinessException;
import com.pig4cloud.pig.prod.model.Category;
import com.pig4cloud.pig.prod.model.CreateProductRequest;
import com.pig4cloud.pig.prod.model.PageResult;
import com.pig4cloud.pig.prod.model.Product;
import com.pig4cloud.pig.prod.model.ProductStatus;
import com.pig4cloud.pig.prod.repository.InMemoryProdRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 商品核心服务单元测试：不启动 Spring 上下文，直接 new service + repo。
 */
class ProductServiceTest {

	private static final Pattern SPU_CODE = Pattern.compile("^SPU\\d{8}\\d{4}$");

	private final InMemoryProdRepository repository = new InMemoryProdRepository();

	/** INV Feign 客户端不存在时的 ObjectProvider（getIfAvailable 返回 null，触发降级）。 */
	private static ObjectProvider<com.pig4cloud.pig.prod.client.RemoteInvStockService> nullProvider() {
		return new ObjectProvider<>() {
			@Override
			public com.pig4cloud.pig.prod.client.RemoteInvStockService getObject() {
				return null;
			}

			@Override
			public com.pig4cloud.pig.prod.client.RemoteInvStockService getObject(Object... args) {
				return null;
			}

			@Override
			public com.pig4cloud.pig.prod.client.RemoteInvStockService getIfAvailable() {
				return null;
			}

			@Override
			public com.pig4cloud.pig.prod.client.RemoteInvStockService getIfUnique() {
				return null;
			}
		};
	}

	private ProductService newService() {
		return new ProductService(repository, nullProvider());
	}

	private CreateProductRequest request(String name, String price) {
		return new CreateProductRequest(name, 1L, new BigDecimal(price),
				List.of(new CreateProductRequest.SkuItem(null, "默认规格", new BigDecimal(price))));
	}

	@Test
	void createsProductWithGeneratedSpuCodeAndDraftStatus() {
		Product product = newService().createProduct(request("智能保温杯", "99.00"));

		assertTrue(SPU_CODE.matcher(product.getSpuCode()).matches(), "SPU编号应为 SPU+yyyyMMdd+4位流水号");
		assertEquals(ProductStatus.DRAFT, product.getStatus());
		assertEquals(1, product.getSkus().size());
		assertTrue(product.getSkus().get(0).skuCode().startsWith(product.getSpuCode()));
	}

	@Test
	void duplicateNameRejected() {
		ProductService service = newService();
		service.createProduct(request("智能保温杯", "99.00"));
		assertThrows(BusinessException.class, () -> service.createProduct(request("智能保温杯", "88.00")));
	}

	@Test
	void invalidNameLengthRejected() {
		ProductService service = newService();
		assertThrows(BusinessException.class, () -> service.createProduct(request("杯", "9.9")));
	}

	@Test
	void draftCannotGoOffShelfDirectly() {
		Product product = newService().createProduct(request("折叠雨伞", "49.00"));
		assertThrows(BusinessException.class, () -> newService().offShelf(product.getId()));
	}

	@Test
	void offShelfTwiceRejected() {
		ProductService service = newService();
		Product product = service.createProduct(request("蓝牙音箱", "199.00"));
		service.publish(product.getId());
		service.offShelf(product.getId());
		assertThrows(BusinessException.class, () -> service.offShelf(product.getId()));
	}

	@Test
	void publishWithoutSkuRejected() {
		ProductService service = newService();
		Product product = service.createProduct(new CreateProductRequest("无SKU商品", 1L, new BigDecimal("10.00"), List.of()));
		assertThrows(BusinessException.class, () -> service.publish(product.getId()));
	}

	@Test
	void publishThenOffShelfFollowsStateMachine() {
		ProductService service = newService();
		Product product = service.createProduct(request("机械键盘", "299.00"));
		assertEquals(ProductStatus.PUBLISHED, service.publish(product.getId()).getStatus());
		assertEquals(ProductStatus.OFF_SHELF, service.offShelf(product.getId()).getStatus());
	}

	@Test
	void onlyDraftDeletable() {
		ProductService service = newService();
		Product draft = service.createProduct(request("草稿商品A", "10.00"));
		service.deleteProduct(draft.getId());

		Product published = service.createProduct(request("已上架商品B", "20.00"));
		service.publish(published.getId());
		assertThrows(BusinessException.class, () -> service.deleteProduct(published.getId()));
	}

	@Test
	void pagedQueryFiltersByKeywordCategoryAndPrice() {
		ProductService service = newService();
		Category root = repository.saveCategory(new Category(repository.nextCategoryId(), "数码", 0));
		service.createProduct(new CreateProductRequest("无线鼠标", null, new BigDecimal("59.00"), List.of()));
		Product keyboard = service.createProduct(new CreateProductRequest("机械键盘", root.id(), new BigDecimal("299.00"),
				List.of(new CreateProductRequest.SkuItem(null, "红轴", new BigDecimal("299.00")))));

		PageResult<Product> byKeyword = service.query("键盘", null, null, null, 1, 10);
		assertEquals(1, byKeyword.total());
		assertEquals(keyboard.getId(), byKeyword.records().get(0).getId());

		PageResult<Product> byCategory = service.query(null, root.id(), null, null, 1, 10);
		assertEquals(1, byCategory.total());

		// 价格区间 [100,500]：无线鼠标59、机械键盘299，只有键盘命中
		PageResult<Product> byPrice = service.query(null, null, new BigDecimal("100"), new BigDecimal("500"), 1, 10);
		assertEquals(1, byPrice.total());
		assertEquals(keyboard.getId(), byPrice.records().get(0).getId());

		PageResult<Product> all = service.query(null, null, null, null, 1, 10);
		assertEquals(2, all.total());
	}

	@Test
	void categoryTreeIsThreeLevels() {
		CategoryService categoryService = new CategoryService(repository);
		Category root = categoryService.createCategory("数码", 0);
		Category second = categoryService.createCategory("外设", root.id());
		Category third = categoryService.createCategory("键盘", second.id());

		assertThrows(BusinessException.class, () -> categoryService.createCategory("键帽", third.id()));
		assertEquals(1, categoryService.categoryTree().size());
		assertEquals(root.id(), repository.findCategory(root.id()).orElseThrow().id());
	}

}