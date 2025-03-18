package com.dsmentoring.ldapapi.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long expirationTime;

    @Value("${jwt.issuer}")
    private String issuer;

    private Key key; // application.properties에 있는 Key 객체 저장

    @PostConstruct
    public void init() {
        if (secretKey == null || secretKey.isEmpty()) {
            throw new IllegalStateException("JWT SecretKey가 올바르게 주입되지 않았습니다.");
        }
        if (issuer == null || issuer.isEmpty()) {
            throw new IllegalStateException("JWT Issuer가 올바르게 주입되지 않았습니다.");
        }

        // secretKey Base64 디코딩하여 Key 객체 변환
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        key = Keys.hmacShaKeyFor(keyBytes);

        System.out.println("JWT 설정 완료: SecretKey 및 Issuer 정상 주입됨");
    }

    // ✅ JWT 생성 메서드
    public String generateToken(String bindDn) {
        return Jwts.builder()
                .setSubject(bindDn) // 사용자 식별 정보
                .setIssuer(issuer) // 발급자
                .setIssuedAt(new Date()) // 발급 시간
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime)) // 만료 시간
                .signWith(key, SignatureAlgorithm.HS256) // ✅ Key 객체로 서명
                .compact();
    }

    // ✅ JWT 검증 및 파싱
    public Claims validateToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null; // 토큰이 유효하지 않으면 null 반환
        }
    }
}
