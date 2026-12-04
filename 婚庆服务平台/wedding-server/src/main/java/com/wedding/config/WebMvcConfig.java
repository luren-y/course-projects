package com.wedding.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * Web MVC 配置:静态资源映射(上传目录)
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${upload.path:./upload}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // /upload/** → 本地磁盘上传目录
        String location = new File(uploadPath).getAbsolutePath() + File.separator;
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + location);
    }
}
