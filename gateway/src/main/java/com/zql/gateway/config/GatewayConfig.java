package com.zql.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Gateway配置属性
 *
 * @author zql
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "gateway")
public class GatewayConfig {

    /**
     * 跳过认证的路径
     */
    private List<String> skipAuthPaths = new ArrayList<>();

    /**
     * JWT配置
     */
    private Jwt jwt = new Jwt();

    @Data
    public static class Jwt {
        /**
         * JWT密钥
         */
        private String secret = "xiTom-secret-key-for-jwt-token-generation-and-validation";

        /**
         * JWT过期时间（毫秒）
         */
        private Long expiration = 604800000L;
    }
}
