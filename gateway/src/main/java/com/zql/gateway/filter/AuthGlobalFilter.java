package com.zql.gateway.filter;

import com.alibaba.fastjson2.JSON;
import com.zql.common.constant.GatewayConstant;
import com.zql.common.entity.Result;
import com.zql.common.util.JwtUtil;
import com.zql.gateway.config.GatewayConfig;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 认证全局过滤器
 *
 * @author zql
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final GatewayConfig gatewayConfig;
    private final PathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 检查是否需要跳过认证
        if (shouldSkipAuth(path)) {
            return chain.filter(exchange);
        }

        // 获取Token
        String token = extractToken(request);
        if (token == null || token.isEmpty()) {
            return unauthorized(exchange, "未提供认证Token");
        }

        // 验证Token
        Claims claims = JwtUtil.parseToken(token, gatewayConfig.getJwt().getSecret());
        if (claims == null) {
            return unauthorized(exchange, "Token无效");
        }

        // 检查Token是否过期
        if (claims.getExpiration().before(new java.util.Date())) {
            return unauthorized(exchange, "Token已过期");
        }

        // 提取用户信息并添加到请求头
        String userId = claims.getSubject();
        String username = (String) claims.get("username");

        ServerHttpRequest mutatedRequest = request.mutate()
                .header(GatewayConstant.USER_ID_HEADER, userId)
                .header(GatewayConstant.USERNAME_HEADER, username != null ? username : "")
                .build();

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();

        return chain.filter(mutatedExchange);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 100;
    }

    /**
     * 检查是否需要跳过认证
     */
    private boolean shouldSkipAuth(String path) {
        List<String> skipPaths = gatewayConfig.getSkipAuthPaths();
        for (String skipPath : skipPaths) {
            if (pathMatcher.match(skipPath, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 提取Token
     */
    private String extractToken(ServerHttpRequest request) {
        String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith(GatewayConstant.TOKEN_PREFIX)) {
            return authorization.substring(GatewayConstant.TOKEN_PREFIX.length());
        }
        return null;
    }

    /**
     * 返回未授权响应
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Result<String> result = Result.fail(401, message);
        String body = JSON.toJSONString(result);
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));

        return response.writeWith(Mono.just(buffer));
    }
}
