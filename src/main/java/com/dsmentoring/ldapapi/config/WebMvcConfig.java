package com.dsmentoring.ldapapi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Swagger, API, 정적 파일 제외한 나머지 모든 경로를 index.html로 포워딩
        registry.addViewController("/{spring:(?!swagger-ui|v3|swagger-resources|api|webjars)[a-zA-Z0-9\\-_]+}")
                .setViewName("forward:/index.html");

        registry.addViewController("/**/{spring:(?!swagger-ui|v3|swagger-resources|api|webjars)[a-zA-Z0-9\\-_]+}")
                .setViewName("forward:/index.html");
    }
}
