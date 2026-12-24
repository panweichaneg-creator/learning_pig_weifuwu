package com.pig4cloud.pig.store.model;

/**
 * 门店档案：storeCode 全局唯一（如 ST001），manager 为店长姓名。
 */
// AI辅助: GitHub Copilot 生成代码骨架，人工审查: 业务规则与接口契约逐条核对
// 审查结论: 符合 STORE 子系统需求说明
public record Store(long id, String storeCode, String name, String address, String manager, StoreStatus status) {

	public Store withStatus(StoreStatus newStatus) {
		return new Store(id, storeCode, name, address, manager, newStatus);
	}

}
