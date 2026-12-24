package com.pig4cloud.pig.bi.api;

import com.pig4cloud.pig.bi.service.BiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Feign 连通性测试接口：验证 BI → SYS 的调用链路，SYS 不可达时返回降级说明。 */
@RestController
@RequestMapping("/demo")
@Tag(name = "BI 联调演示", description = "通过 Feign 查询 SYS 用户（连通性验证）")
public class RemoteSysTestController {

	private final BiService biService;

	public RemoteSysTestController(BiService biService) {
		this.biService = biService;
	}

	@GetMapping("/remote-sys-user/{id}")
	@Operation(summary = "Feign 调用 SYS GET /sys/users/{id}（连通性验证）")
	public Map<String, Object> remoteSysUser(@PathVariable long id) {
		return biService.fetchRemoteSysUser(id);
	}

}