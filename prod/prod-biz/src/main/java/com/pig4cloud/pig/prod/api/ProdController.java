package com.pig4cloud.pig.prod.api;

import com.pig4cloud.pig.prod.model.Category;
import com.pig4cloud.pig.prod.model.CreateProductRequest;
import com.pig4cloud.pig.prod.model.PageResult;
import com.pig4cloud.pig.prod.model.Product;
import com.pig4cloud.pig.prod.model.SaveCategoryRequest;
import com.pig4cloud.pig.prod.service.CategoryService;
import com.pig4cloud.pig.prod.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商品与分类接口：位于 /prod/**，供后台管理与 ORDER/STORE/SCM 等服务读取。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 PROD/INV 子系统需求说明
@RestController
@RequestMapping("/prod")
@Tag(name = "PROD 商品管理", description = "SPU/SKU 维护、上下架状态机与三级分类")
public class ProdController {

	private final ProductService productService;

	private final CategoryService categoryService;

	public ProdController(ProductService productService, CategoryService categoryService) {
		this.productService = productService;
		this.categoryService = categoryService;
	}

	@PostMapping("/products")
	@Operation(summary = "新增商品（SPU+多SKU，状态默认草稿，SPU编号自动生成）")
	public Product createProduct(@Valid @RequestBody CreateProductRequest request) {
		return productService.createProduct(request);
	}

	@GetMapping("/products")
	@Operation(summary = "分页查询商品：名称关键字+分类+价格区间")
	public PageResult<Product> queryProducts(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Long categoryId, @RequestParam(required = false) BigDecimal minPrice,
			@RequestParam(required = false) BigDecimal maxPrice, @RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "20") int size) {
		return productService.query(keyword, categoryId, minPrice, maxPrice, page, size);
	}

	@GetMapping("/products/{id}")
	@Operation(summary = "查询商品详情（含 SKU 列表）")
	public Product getProduct(@PathVariable long id) {
		return productService.getProduct(id);
	}

	@PutMapping("/products/{id}")
	@Operation(summary = "修改商品信息（名称/分类/价格，状态需走上下架接口）")
	public Product updateProduct(@PathVariable long id, @Valid @RequestBody CreateProductRequest request) {
		return productService.updateProduct(id, request);
	}

	@DeleteMapping("/products/{id}")
	@Operation(summary = "删除商品（仅草稿状态可删）")
	public String deleteProduct(@PathVariable long id) {
		productService.deleteProduct(id);
		return "ok";
	}

	@PostMapping("/products/{id}/publish")
	@Operation(summary = "上架：草稿→已上架（需至少一个 SKU 且 INV 可用库存>0）")
	public Product publish(@PathVariable long id) {
		return productService.publish(id);
	}

	@PostMapping("/products/{id}/off-shelf")
	@Operation(summary = "下架：已上架→已下架（已下架再下架报错）")
	public Product offShelf(@PathVariable long id) {
		return productService.offShelf(id);
	}

	@PostMapping("/categories")
	@Operation(summary = "新增分类（三级自关联，parentId=0 为根）")
	public Category createCategory(@Valid @RequestBody SaveCategoryRequest request) {
		return categoryService.createCategory(request.name(), request.parentId());
	}

	@GetMapping("/categories")
	@Operation(summary = "查询全部分类（平铺）")
	public List<Category> listCategories() {
		return categoryService.listCategories();
	}

	@GetMapping("/categories/tree")
	@Operation(summary = "查询三级分类树")
	public List<Map<String, Object>> categoryTree() {
		return categoryService.categoryTree();
	}

	@GetMapping("/categories/children")
	@Operation(summary = "按父ID查子分类，parentId=0 返回一级根分类")
	public List<Category> listChildren(@RequestParam(defaultValue = "0") long parentId) {
		return categoryService.listChildren(parentId);
	}

	@PutMapping("/categories/{id}")
	@Operation(summary = "重命名分类")
	public Category renameCategory(@PathVariable long id, @Valid @RequestBody SaveCategoryRequest request) {
		return categoryService.renameCategory(id, request.name());
	}

	@DeleteMapping("/categories/{id}")
	@Operation(summary = "删除分类（有子分类时拒绝）")
	public String deleteCategory(@PathVariable long id) {
		categoryService.deleteCategory(id);
		return "ok";
	}

	@GetMapping("/health")
	@Operation(summary = "健康检查")
	public String health() {
		return "ok";
	}

}