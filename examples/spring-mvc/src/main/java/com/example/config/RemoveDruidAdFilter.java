package com.example.config;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 去除Druid监控页面底部广告的过滤器
 * 
 * 工作原理：
 * 1. 尝试修改common.js（可能无法拦截到JAR包内的资源）
 * 2. 向HTML页面注入CSS和JavaScript代码，通过3种方式移除广告：
 *    - CSS隐藏
 *    - 劫持setInterval
 *    - MutationObserver监控
 */
public class RemoveDruidAdFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化方法，可以为空
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 使用响应包装器来捕获输出
        ResponseWrapper responseWrapper = new ResponseWrapper(httpResponse);
        
        // 执行请求
        chain.doFilter(httpRequest, responseWrapper);
        
        // 获取响应内容
        String responseContent = responseWrapper.getContent();
        
        // ===== 针对 HTML 页面的处理=====
        // 选中所有的footer标记，强制隐藏
        if (responseContent.contains("</head>")) {
            String adBlockCode = "<style type=\"text/css\">.footer{display:none!important;}</style>";
            responseContent = responseContent.replace("</head>", adBlockCode + "</head>");
        }
        
        // 写回修改后的内容
        byte[] bytes = responseContent.getBytes("UTF-8");
        response.setContentLength(bytes.length);
        response.getWriter().write(responseContent);
    }

    @Override
    public void destroy() {
        // 销毁方法，可以为空
    }

    /**
     * 响应包装器，用于捕获响应内容
     */
    private static class ResponseWrapper extends javax.servlet.http.HttpServletResponseWrapper {
        
        private ByteArrayOutputStream buffer;
        private PrintWriter writer;
        
        public ResponseWrapper(HttpServletResponse response) {
            super(response);
            buffer = new ByteArrayOutputStream();
        }
        
        @Override
        public PrintWriter getWriter() throws IOException {
            if (writer == null) {
                writer = new PrintWriter(buffer);
            }
            return writer;
        }
        
        @Override
        public ServletOutputStream getOutputStream() throws IOException {
            return new ServletOutputStream() {
                @Override
                public void write(int b) throws IOException {
                    buffer.write(b);
                }
                
                @Override
                public boolean isReady() {
                    return true;
                }
                
                @Override
                public void setWriteListener(WriteListener writeListener) {
                    // Not implemented
                }
            };
        }
        
        public String getContent() throws IOException {
            if (writer != null) {
                writer.flush();
            }
            return buffer.toString("UTF-8");
        }
    }
}
