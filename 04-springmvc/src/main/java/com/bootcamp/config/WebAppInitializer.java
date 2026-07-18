package com.bootcamp.config;

import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

import javax.servlet.Filter;

/**
 * Web 应用初始化器
 * 
 * 替代传统的 web.xml 配置
 * 
 * Servlet 3.0+ 支持通过 Java 代码配置 Web 应用
 */
public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {
    
    /**
     * 配置 Spring 根容器（Service、DAO 层）
     * 
     * 返回 Spring 配置类
     */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[]{SpringConfig.class};
    }
    
    /**
     * 配置 SpringMVC 容器（Controller 层）
     * 
     * 返回 SpringMVC 配置类
     */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{WebConfig.class};
    }
    
    /**
     * 配置 DispatcherServlet 的 URL 映射
     * 
     * "/" 表示拦截所有请求（包括静态资源，但不包括 *.jsp）
     * "/*" 表示拦截所有请求（包括 *.jsp，不推荐）
     */
    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }
    
    /**
     * 配置过滤器
     * 
     * CharacterEncodingFilter：设置请求和响应的字符编码
     */
    @Override
    protected Filter[] getServletFilters() {
        CharacterEncodingFilter characterEncodingFilter = new CharacterEncodingFilter();
        characterEncodingFilter.setEncoding("UTF-8");
        characterEncodingFilter.setForceEncoding(true);
        
        return new Filter[]{characterEncodingFilter};
    }
}
