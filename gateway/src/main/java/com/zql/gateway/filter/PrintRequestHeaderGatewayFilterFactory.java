package com.zql.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.Arrays;
import java.util.List;

/**
 * 自定义请求头打印过滤器工厂
 *
 * 使用方式：filters: - PrintRequestHeader=headerName1,headerName2
 *
 * @author zql
 */
@Slf4j
@Component
public class PrintRequestHeaderGatewayFilterFactory extends AbstractGatewayFilterFactory<PrintRequestHeaderGatewayFilterFactory.Config> {

    public PrintRequestHeaderGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return Arrays.asList("headers");
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // 打印指定的请求头
            if (config.getHeaders() != null && !config.getHeaders().isEmpty()) {
                for (String headerName : config.getHeaders()) {
                    String headerValue = exchange.getRequest().getHeaders().getFirst(headerName);
                    log.info("[Gateway] 请求头: {} = {}", headerName, headerValue);
                }
            } else {
                // 打印所有请求头
                log.info("[Gateway] 所有请求头: {}", exchange.getRequest().getHeaders());
            }

            // 继续执行
            return chain.filter(exchange);
        };
    }

    /**
     * 过滤器配置类
     */
    public static class Config {
        /**
         * 需要打印的请求头名称列表
         */
        private List<String> headers;

        public List<String> getHeaders() {
            return headers;
        }

        public void setHeaders(List<String> headers) {
            this.headers = headers;
        }
    }
}
