package org.example.expert.global.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.example.expert.domain.user.enums.UserRole;
import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.security.AuthUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.security.Key;
import java.util.Base64;
import java.util.Date;

@Slf4j(topic = "JwtUtil")
@Component
public class JwtUtil {

    private static final String BEARER_PREFIX = "Bearer ";
	private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final long TOKEN_TIME = 60 * 60 * 1000L; // 60분

    @Value("${jwt.secret.key}")
    private String secretKey;
    private Key key;
    private final SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

    @PostConstruct
    public void init() {
        byte[] bytes = Base64.getDecoder().decode(secretKey);
        key = Keys.hmacShaKeyFor(bytes);
    }

    public String createToken(Long userId, String nickname, String email, UserRole userRole) {
        Date date = new Date();

        return BEARER_PREFIX +
                Jwts.builder()
					.setSubject(String.valueOf(userId))
					.claim("nickname", nickname)
					.claim("email", email)
					.claim("userRole", userRole)
					.setExpiration(new Date(date.getTime() + TOKEN_TIME))
					.setIssuedAt(date) // 발급일
					.signWith(key, signatureAlgorithm) // 암호화 알고리즘
					.compact();
    }

	public String resolveToken(HttpServletRequest request) {
		return resolveToken(request.getHeader(AUTHORIZATION_HEADER));
	}

	public String resolveToken(String header) {
		if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
			return header.substring(BEARER_PREFIX.length());
		}
		return null;
	}

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

	public ErrorCode validateToken(String token) {
		try {
			extractClaims(token);
			return null;
		} catch (ExpiredJwtException e) {
			log.warn("만료된 JWT token 입니다.");
			return ErrorCode.EXPIRED_TOKEN;
		} catch (UnsupportedJwtException e) {
			log.warn("지원되지 않는 JWT 토큰 입니다.");
			return ErrorCode.UNSUPPORTED_TOKEN;
		} catch (JwtException | IllegalArgumentException e) {
			log.warn("유효하지 않는 JWT 입니다.");
			return ErrorCode.INVALID_TOKEN;
		}
	}

	public AuthUser getAuthUser(String token) {
		Claims claims = extractClaims(token);
		return new AuthUser(
			Long.parseLong(claims.getSubject()),
			claims.get("nickname", String.class),
			claims.get("email", String.class),
			UserRole.of(claims.get("userRole", String.class))
		);
	}
}
