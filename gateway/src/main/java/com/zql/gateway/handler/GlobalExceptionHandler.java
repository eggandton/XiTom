package com.zql.gateway.handler;

import com.alibaba.fastjson2.JSON;
import com.zql.common.entity.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * 全局异常处理器
 *
 * @author zql
 */
@Slf4j
@Order(-1)
@Component
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();

        if (response.isCommitted()) {
            return Mono.error(ex);
        }

        // 设置响应头
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        int code;
        String message;

        if (ex instanceof ResponseStatusException rse) {
            response.setStatusCode(rse.getStatusCode());
            code = rse.getStatusCode().value();
            message = rse.getReason() != null ? rse.getReason() : rse.getStatusCode().toString();
        } else {
            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            code = HttpStatus.INTERNAL_SERVER_ERROR.value();
            message = "网关内部错误";
        }

        // 记录异常日志
        log.error("[Gateway] 异常: code={}, message={}, path={}",
                code, message, exchange.getRequest().getURI().getPath(), ex);

        // 构建响应
        Result<Void> result = Result.fail(code, message);
        String body = JSON.toJSONString(result);
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));

        return response.writeWith(Mono.just(buffer));
    }
}
