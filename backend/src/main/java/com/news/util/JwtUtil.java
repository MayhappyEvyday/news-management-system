package com.news.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {
    
    @Value("${news.jwt.secret}")
    private String secret;
    
    @Value("${news.jwt.expiration}")
    private Long expiration;
    
    @Value("${news.jwt.remember-me-expiration}")
    private Long rememberMeExpiration;
    
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        // 如果密钥长度不足64字节，使用SHA-512扩展（SHA-512输出正好64字节）
        if (keyBytes.length < 64) {
            try {
                java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-512");
                keyBytes = digest.digest(keyBytes); // SHA-512输出正好64字节
            } catch (Exception e) {
                // 如果扩展失败，使用Keys生成一个安全的密钥
                return Keys.secretKeyFor(SignatureAlgorithm.HS512);
            }
        } else if (keyBytes.length > 64) {
            // 如果超过64字节，截取前64字节
            byte[] finalKey = new byte[64];
            System.arraycopy(keyBytes, 0, finalKey, 0, 64);
            keyBytes = finalKey;
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    public String generateToken(Long userId, String username, String role, boolean rememberMe) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);
        
        long exp = rememberMe ? rememberMeExpiration : expiration;
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + exp);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }
    
    public Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }
    
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            Object userIdObj = claims.get("userId");
            if (userIdObj == null) {
                return null;
            }
            if (userIdObj instanceof Long) {
                return (Long) userIdObj;
            } else if (userIdObj instanceof Integer) {
                return ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof Number) {
                return ((Number) userIdObj).longValue();
            } else {
                // 尝试转换为Long
                try {
                    return Long.parseLong(userIdObj.toString());
                } catch (Exception e) {
                    return null;
                }
            }
        }
        return null;
    }
    
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.getSubject();
        }
        return null;
    }
    
    public String getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.get("role", String.class);
        }
        return null;
    }
    
    public boolean isTokenExpired(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.getExpiration().before(new Date());
        }
        return true;
    }
    
    public boolean validateToken(String token) {
        return !isTokenExpired(token);
    }
}

