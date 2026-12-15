USE `pig`;

SET @base_menu_id = (SELECT COALESCE(MAX(`menu_id`), 0) FROM `sys_menu`);

INSERT INTO `sys_menu` (`menu_id`, `name`, `permission`, `parent_id`, `visible`, `sort_order`, `menu_type`, `del_flag`)
SELECT @base_menu_id + permission_rows.offset_id, permission_rows.permission_name,
	permission_rows.permission_code, 1000, '0', permission_rows.offset_id, '1', '0'
FROM (
	SELECT 1 AS offset_id, '商品分类查询' AS permission_name, 'product:category:query' AS permission_code
	UNION ALL SELECT 2, '商品分类新增', 'product:category:create'
	UNION ALL SELECT 3, '商品分类修改', 'product:category:update'
	UNION ALL SELECT 4, '商品分类删除', 'product:category:delete'
	UNION ALL SELECT 5, '商品属性查询', 'product:attribute:query'
	UNION ALL SELECT 6, '商品属性新增', 'product:attribute:create'
	UNION ALL SELECT 7, '商品属性删除', 'product:attribute:delete'
	UNION ALL SELECT 8, 'SPU 查询', 'product:spu:query'
	UNION ALL SELECT 9, 'SPU 新增', 'product:spu:create'
	UNION ALL SELECT 10, 'SPU 修改', 'product:spu:update'
	UNION ALL SELECT 11, 'SPU 发布', 'product:spu:publish'
	UNION ALL SELECT 12, 'SPU 下架', 'product:spu:offline'
	UNION ALL SELECT 13, 'SPU 上架', 'product:spu:online'
	UNION ALL SELECT 14, 'SPU 删除', 'product:spu:delete'
	UNION ALL SELECT 15, 'SKU 新增', 'product:sku:create'
	UNION ALL SELECT 16, 'SKU 修改', 'product:sku:update'
	UNION ALL SELECT 17, 'SKU 改价', 'product:sku:price'
	UNION ALL SELECT 18, 'SKU 状态修改', 'product:sku:status'
	UNION ALL SELECT 19, 'SKU 删除', 'product:sku:delete'
) AS permission_rows
WHERE NOT EXISTS (
	SELECT 1 FROM `sys_menu` existing WHERE existing.`permission` = permission_rows.permission_code
);

INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT role_row.`role_id`, menu_row.`menu_id`
FROM `sys_role` role_row
JOIN `sys_menu` menu_row ON menu_row.`permission` IN (
	'product:category:query', 'product:category:create', 'product:category:update', 'product:category:delete',
	'product:attribute:query', 'product:attribute:create', 'product:attribute:delete',
	'product:spu:query', 'product:spu:create', 'product:spu:update', 'product:spu:publish',
	'product:spu:offline', 'product:spu:online', 'product:spu:delete',
	'product:sku:create', 'product:sku:update', 'product:sku:price', 'product:sku:status', 'product:sku:delete'
)
WHERE role_row.`role_code` = 'ROLE_ADMIN';
