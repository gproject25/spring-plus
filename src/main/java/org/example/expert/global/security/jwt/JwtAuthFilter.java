package org.example.expert.global.security.jwt;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.security.AuthUser;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

	private static final String AUTHORIZATION_HEADER = "Authorization";

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return request.getRequestURI().startsWith("/auth");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
		FilterChain filterChain) throws ServletException, IOException {

		// 1. 요청 헤더에서 토큰 추출 (없으면 null)
		String token = jwtUtil.resolveToken(request);

		if (token != null) {
			// 2. 토큰 검증 (유효하면 null, 아니면 ErrorCode)
			ErrorCode error = jwtUtil.validateToken(token);

			if (error == null) {
				AuthUser authUser = jwtUtil.getAuthUser(token);

				// 3. Spring Security 가 이해하는 Authentication 객체 생성
				UsernamePasswordAuthenticationToken authentication =
					UsernamePasswordAuthenticationToken.authenticated(authUser, null, List.of(new SimpleGrantedAuthority("ROLE_" + authUser.getUserRole().name())));

				SecurityContextHolder.getContext().setAuthentication(authentication);
			} else {
				// 토큰이 만료/위조됨 -> 여기서 응답하지 않고 표시만 (entry point 가 읽음)
				request.setAttribute("authError", error);
			}
		}

		filterChain.doFilter(request, response);
	}
}
