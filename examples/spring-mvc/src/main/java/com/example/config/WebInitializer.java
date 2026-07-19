package com.example.config;

import com.alibaba.druid.support.http.StatViewServlet;
import com.alibaba.druid.support.http.WebStatFilter;
import javax.servlet.FilterRegistration;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;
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

    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        super.onStartup(servletContext);
        
        // ===== 1. 注册去广告 Filter（必须在 StatViewServlet 之前） =====
        FilterRegistration.Dynamic removeAdFilter = 
            servletContext.addFilter("RemoveDruidAdFilter", new RemoveDruidAdFilter());
        removeAdFilter.addMappingForUrlPatterns(null, false, "/druid/*");
        
        // ===== 2. 注册 Druid 监控页面 Servlet =====
        ServletRegistration.Dynamic statViewServlet = 
            servletContext.addServlet("DruidStatView", new StatViewServlet());
        statViewServlet.addMapping("/druid/*");
        
        // 配置监控页面访问参数
        statViewServlet.setInitParameter("loginUsername", "admin");  // 登录用户名
        statViewServlet.setInitParameter("loginPassword", "admin");  // 登录密码
        statViewServlet.setInitParameter("resetEnable", "false");    // 禁用重置按钮
        // statViewServlet.setInitParameter("allow", "127.0.0.1");   // IP白名单（可选）
        
        // ===== 3. 注册 Druid Web 监控 Filter =====
        FilterRegistration.Dynamic webStatFilter = 
            servletContext.addFilter("DruidWebStatFilter", new WebStatFilter());
        webStatFilter.addMappingForUrlPatterns(null, false, "/*");
        
        // 配置 Filter 参数
        webStatFilter.setInitParameter("exclusions", "*.js,*.css,*.gif,*.jpg,*.png,*.ico,/druid/*");
        webStatFilter.setInitParameter("profileEnable", "true");  // 监控单个URL调用
    }
}