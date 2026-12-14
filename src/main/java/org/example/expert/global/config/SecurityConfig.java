package org.example.expert.global.config;

import org.example.expert.global.exception.ErrorCode;
import org.example.expert.global.security.SecurityResponseWriter;
import org.example.expert.global.security.jwt.JwtAuthFilter;
import org.example.expert.global.security.jwt.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
	private final SecurityResponseWriter responseWriter;
	private final JwtUtil jwtUtil;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		return http
			.csrf(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.logout(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			// 예외 처리
			.exceptionHandling(exception -> exception
				.authenticationEntryPoint((request, response, e) -> {
					ErrorCode error = (ErrorCode) request.getAttribute("authError");
					responseWriter.write(response, error != null ? error : ErrorCode.TOKEN_REQUIRED);
				})
				.accessDeniedHandler((request, response, e) ->
					responseWriter.write(response, ErrorCode.ACCESS_DENIED))
			)
			// 권한
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/auth/signup", "/auth/signin", "/error", "/ws/**", "/chat.html").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.anyRequest().authenticated()
			)

			.addFilterBefore(new JwtAuthFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class)
			.build();
	}

}
