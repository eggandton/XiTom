package com.zql.common.constant;

/**
 * Gateway常量
 *
 * @author zql
 */
public interface GatewayConstant {

    /**
     * 请求头前缀
     */
    String HEADER_PREFIX = "X-Gateway-";

    /**
     * 请求开始时间请求头
     */
    String START_TIME_HEADER = HEADER_PREFIX + "Start-Time";

    /**
     * 请求ID请求头
     */
    String REQUEST_ID_HEADER = HEADER_PREFIX + "Request-Id";

    /**
     * 来源服务请求头
     */
    String SOURCE_SERVICE_HEADER = HEADER_PREFIX + "Source-Service";

    /**
     * 目标服务请求头
     */
    String TARGET_SERVICE_HEADER = HEADER_PREFIX + "Target-Service";

    /**
     * 用户ID请求头
     */
    String USER_ID_HEADER = HEADER_PREFIX + "User-Id";

    /**
     * 用户名请求头
     */
    String USERNAME_HEADER = HEADER_PREFIX + "Username";

    /**
     * Token请求头
     */
    String TOKEN_HEADER = "Authorization";

    /**
     * Token前缀
     */
    String TOKEN_PREFIX = "Bearer ";

    /**
     * 跳过认证的路径
     */
    String SKIP_AUTH_PATHS = "/auth/**,/public/**";

    /**
     * 跳过限流的路径
     */
    String SKIP_RATE_LIMIT_PATHS = "/health/**";
}
