package com.example.config;

import com.example.config.WebConfig;
import jakarta.servlet.ServletContext;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class[]{AppConfig.class};  // 父容器
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[]{WebConfig.class};  // 子容器
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};  // DispatcherServlet 拦截所有请求
    }
}