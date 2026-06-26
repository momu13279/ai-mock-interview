package com.aimiterview.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 在PC端（Electron）模式下，从frontend目录提供静态文件
        // 检测frontend目录是否存在（PC模式下在 ../frontend）
        String appDir = System.getProperty("user.dir");
        Path frontendPath = Paths.get(appDir, "..", "frontend").toAbsolutePath().normalize();

        if (frontendPath.toFile().exists()) {
            String location = "file:///" + frontendPath.toString().replace("\\", "/") + "/";
            registry.addResourceHandler("/**")
                    .addResourceLocations(location);
        }
    }
}
