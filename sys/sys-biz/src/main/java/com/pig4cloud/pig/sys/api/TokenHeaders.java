package com.pig4cloud.pig.sys.api;

/** Authorization 头的解析工具：支持 "Bearer xxx" 与裸 token。 */
final class TokenHeaders {

	private TokenHeaders() {
	}

	static String resolve(String authorization) {
		if (authorization == null || authorization.isBlank()) {
			return null;
		}
		if (authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
			return authorization.substring(7).trim();
		}
		return authorization.trim();
	}

}