package com.example.unmyeong.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/**
 * 관리자가 올린 이미지 폴더(app.upload-dir)를 /uploads/** 주소로 보여 준다.
 * (로그인한 사람만 볼 수 있다 — SecurityConfig 의 anyRequest().authenticated())
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String uploadLocation;

    public WebConfig(@Value("${app.upload-dir:./uploads}") String uploadDir) {
        String uri = Path.of(uploadDir).toAbsolutePath().normalize().toUri().toString(); // file:///…/uploads
        this.uploadLocation = uri.endsWith("/") ? uri : uri + "/"; // 폴더가 아직 없으면 끝의 / 가 빠지므로 붙인다
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**").addResourceLocations(uploadLocation);
    }
}
