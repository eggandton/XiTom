package com.zql.common.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT工具类
 *
 * @author zql
 */
@Slf4j
public class JwtUtil {

    private JwtUtil() {
    }

    /**
     * 默认密钥（生产环境应从配置文件读取）
     */
    private static final String DEFAULT_SECRET = "xiTom-secret-key-for-jwt-token-generation-and-validation";

    /**
     * 默认过期时间（7天）
     */
    private static final long DEFAULT_EXPIRATION = 7 * 24 * 60 * 60 * 1000;

    /**
     * 生成JWT Token
     *
     * @param subject    主题（通常是用户ID）
     * @param claims     自定义声明
     * @param secret     密钥
     * @param expiration 过期时间（毫秒）
     * @return JWT Token
     */
    public static String generateToken(String subject, Map<String, Object> claims, String secret, Long expiration) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setSubject(subject)
                .addClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 生成JWT Token（使用默认密钥和过期时间）
     *
     * @param subject 主题（通常是用户ID）
     * @param claims  自定义声明
     * @return JWT Token
     */
    public static String generateToken(String subject, Map<String, Object> claims) {
        return generateToken(subject, claims, DEFAULT_SECRET, DEFAULT_EXPIRATION);
    }

    /**
     * 解析JWT Token
     *
     * @param token  JWT Token
     * @param secret 密钥
     * @return Claims
     */
    public static Claims parseToken(String token, String secret) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("解析JWT Token失败", e);
            return null;
        }
    }

    /**
     * 解析JWT Token（使用默认密钥）
     *
     * @param token JWT Token
     * @return Claims
     */
    public static Claims parseToken(String token) {
        return parseToken(token, DEFAULT_SECRET);
    }

    /**
     * 从Token中获取主题
     *
     * @param token  JWT Token
     * @param secret 密钥
     * @return 主题
     */
    public static String getSubject(String token, String secret) {
        Claims claims = parseToken(token, secret);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * 从Token中获取主题（使用默认密钥）
     *
     * @param token JWT Token
     * @return 主题
     */
    public static String getSubject(String token) {
        return getSubject(token, DEFAULT_SECRET);
    }

    /**
     * 验证Token是否有效
     *
     * @param token  JWT Token
     * @param secret 密钥
     * @return 是否有效
     */
    public static boolean validateToken(String token, String secret) {
        try {
            Claims claims = parseToken(token, secret);
            return claims != null && !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 验证Token是否有效（使用默认密钥）
     *
     * @param token JWT Token
     * @return 是否有效
     */
    public static boolean validateToken(String token) {
        return validateToken(token, DEFAULT_SECRET);
    }

    /**
     * 刷新Token
     *
     * @param token       原Token
     * @param secret      密钥
     * @param expiration  新的过期时间
     * @return 新Token
     */
    public static String refreshToken(String token, String secret, Long expiration) {
        Claims claims = parseToken(token, secret);
        if (claims == null) {
            return null;
        }
        return generateToken(claims.getSubject(), claims, secret, expiration);
    }
}
