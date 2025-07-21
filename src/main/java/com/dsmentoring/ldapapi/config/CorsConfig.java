package com.dsmentoring.ldapapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowCredentials(true);
        config.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:8080",
                "http://192.168.56.103:8080")); // React 개발 서버 허용, 배포서버도 허용
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With", "Accept")); // OPTIONS 요청
                                                                                                          // 헤더 허용
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")); // OPTIONS 요청 허용
        config.setExposedHeaders(List.of("Authorization", "Content-Type")); // 응답 헤더 노출

        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
