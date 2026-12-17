USE `pig`;

SET @base_menu_id = (SELECT COALESCE(MAX(`menu_id`), 0) FROM `sys_menu`);

INSERT INTO `sys_menu` (`menu_id`, `name`, `permission`, `parent_id`, `visible`, `sort_order`, `menu_type`, `del_flag`)
SELECT @base_menu_id + permission_rows.offset_id, permission_rows.permission_name,
	permission_rows.permission_code, 1000, '0', permission_rows.offset_id, '1', '0'
FROM (
	SELECT 1 AS offset_id, '订单查询' AS permission_name, 'order:order:query' AS permission_code
	UNION ALL SELECT 2, '订单新增', 'order:order:create'
	UNION ALL SELECT 3, '订单修改', 'order:order:update'
	UNION ALL SELECT 4, '订单删除', 'order:order:delete'
) AS permission_rows
WHERE NOT EXISTS (
	SELECT 1 FROM `sys_menu` existing WHERE existing.`permission` = permission_rows.permission_code
);

INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT role_row.`role_id`, menu_row.`menu_id`
FROM `sys_role` role_row
JOIN `sys_menu` menu_row ON menu_row.`permission` IN (
	'order:order:query', 'order:order:create', 'order:order:update', 'order:order:delete'
)
WHERE role_row.`role_code` = 'ROLE_ADMIN';
