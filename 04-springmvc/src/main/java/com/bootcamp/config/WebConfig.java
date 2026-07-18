package com.bootcamp.config;

import com.bootcamp.interceptor.TokenInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.*;

import java.util.List;

/**
 * SpringMVC 配置类
 * 
 * @EnableWebMvc：启用 SpringMVC
 * @ComponentScan：扫描 Controller、ControllerAdvice 等组件
 */
@Configuration
@EnableWebMvc
@ComponentScan({"com.bootcamp.controller", "com.bootcamp.exception"})
public class WebConfig implements WebMvcConfigurer {
    
    /**
     * 配置 JSON 序列化器
     * 
     * 功能：
     * 1. 将 Java 对象转换为 JSON（序列化）
     * 2. 将 JSON 转换为 Java 对象（反序列化）
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        
        ObjectMapper objectMapper = new ObjectMapper();
        // 支持 Java 8 日期时间类型
        objectMapper.registerModule(new JavaTimeModule());
        
        converter.setObjectMapper(objectMapper);
        converters.add(converter);
    }
    
    /**
     * 配置拦截器
     * 
     * 拦截器 vs 过滤器：
     * - 过滤器（Filter）：Servlet 规范，拦截所有请求
     * - 拦截器（Interceptor）：Spring MVC 规范，只拦截 Controller 请求
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tokenInterceptor())
                .addPathPatterns("/**")  // 拦截所有请求
                .excludePathPatterns("/", "/health", "/public/**");  // 白名单
    }
    
    /**
     * Token 拦截器 Bean
     */
    @Bean
    public TokenInterceptor tokenInterceptor() {
        return new TokenInterceptor();
    }
    
    /**
     * 配置静态资源处理
     * 
     * 将静态资源请求交给 Servlet 容器的默认 Servlet 处理
     * 避免被 DispatcherServlet 拦截
     */
    @Override
    public void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer) {
        configurer.enable();
    }
    
    /**
     * 配置 CORS 跨域
     * 
     * 允许前端跨域访问 API
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // 所有接口都支持跨域
                .allowedOrigins("*")  // 允许所有域名
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);  // 预检请求缓存时间（秒）
    }
}
