package com.dsmentoring.ldapapi.config;

import com.dsmentoring.ldapapi.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(withDefaults()) // CORS 설정을 SecurityConfig에서 직접 처리하지 않음
                .csrf(csrf -> csrf.disable()) // CSRF 비활성화 (JWT 사용 시 필요 없음)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 사용
                                                                                                              // 안함
                .authorizeHttpRequests(auth -> auth
                        // Front-end 정적 자원 허용
                        .requestMatchers(
                                "/", "/index.html", "/favicon.ico",
                                "/assets/**", "/assets/css/**", "/assets/js/**", "/dashboard", "/entry/**", "/sync/**")
                        .permitAll()
                        .requestMatchers("/ldap/auth/login",
                                "/swagger-ui/**",
                                "/v3/api-docs/**")
                        .permitAll() // 로그인 API는 인증 없이 접근 가능
                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll() // OPTIONS 요청
                                                                                                         // 허용
                        .anyRequest().authenticated() // 나머지 API는 JWT 인증 필요
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class) // JWT 필터 적용
                .build();
    }
}
