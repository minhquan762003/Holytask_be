package com.mq76.holyTask_be.security;

import com.mq76.holyTask_be.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JwtUtils {

    private final Key key;
    private final long expirationMs;

    /**
     * @param secret khóa ký HS256 dạng Base64 (tối thiểu 32 byte). Để trống => sinh khóa ngẫu nhiên
     *     (token sẽ mất hiệu lực mỗi lần khởi động lại, chỉ nên dùng khi dev).
     */
    public JwtUtils(@Value("${jwt.secret:}") String secret, @Value("${jwt.expiration-ms:86400000}") long expirationMs) {
        this.expirationMs = expirationMs;
        if (secret == null || secret.isBlank()) {
            log.warn("jwt.secret chưa được cấu hình — dùng khóa ngẫu nhiên, token sẽ mất hiệu lực khi restart.");
            this.key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        } else {
            this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        }
    }

    public String generateToken(User user) {
        return Jwts.builder()
            .setSubject(String.valueOf(user.getId()))
            .claim("username", user.getUsername())
            .claim("email", user.getEmail())
            .claim("role", user.getRole())
            .claim("profilePictureUrl", user.getProfilePictureUrl())
            .claim("isActive", user.getIsActive())
            .claim("createdAt", user.getCreatedAt())
            .claim("updatedAt", user.getUpdatedAt())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
            .signWith(key)
            .compact();
    }

    public String extractRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    public Boolean extractIsActive(String token) {
        return parseClaims(token).get("isActive", Boolean.class);
    }

    public String extractUsername(String token) {
        return parseClaims(token).get("username", String.class);
    }

    public Integer extractUserId(String token) {
        return Integer.parseInt(parseClaims(token).getSubject());
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Token đã hết hạn: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("Token không đúng định dạng: {}", e.getMessage());
        } catch (JwtException e) {
            log.warn("Token không hợp lệ: {}", e.getMessage());
        }
        return false;
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
    }
}
