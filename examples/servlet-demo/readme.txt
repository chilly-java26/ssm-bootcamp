代码写了什么？
HelloServlet是一个继承 HttpServlet 的类，加 @WebServlet 指定 URL。
重写 doGet 方法写响应逻辑。

如何运行？
"mvn jetty:run" 启动，浏览器直接访问：http://localhost:8080/hello。

HttpServlet类举个例子？
@WebServlet("/hello")
public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        // 处理 GET 请求
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
        // 处理 POST 请求
    }
}

Servlet和HttpServlet的关系是什么？
Servlet 是一个接口，实现它就能接收 HTTP 请求。
Servlet 接口的 5 个方法
方法	                                    作用
init(ServletConfig)	                        创建时调用一次，做初始化
getServletConfig()	                        获取 Servlet 配置信息
service(ServletRequest, ServletResponse)	每次请求都调用，处理请求
getServletInfo()	                        返回 Servlet 描述信息
destroy()	                                销毁时调用一次，清理资源

HttpServlet 是一个抽象类，继承它就能处理 HTTP 请求。
一、HttpServlet可重写的方法
方法	对应 HTTP 方法	默认行为
doGet(HttpServletRequest, HttpServletResponse)	    GET	返回 405 错误
doPost(HttpServletRequest, HttpServletResponse)	    POST	返回 405 错误
doPut(HttpServletRequest, HttpServletResponse)	    PUT	返回 405 错误
doDelete(HttpServletRequest, HttpServletResponse)	DELETE	返回 405 错误
doHead(HttpServletRequest, HttpServletResponse)	    HEAD	调用 doGet 然后去掉 body
doOptions(HttpServletRequest, HttpServletResponse)	OPTIONS	自动返回支持的 HTTP 方法列表
doTrace(HttpServletRequest, HttpServletResponse)	TRACE	返回 405 错误
二、不可重写的方法（约定，框架用的）
方法	作用
service(HttpServletRequest, HttpServletResponse)	接收请求，根据 HTTP 方法分派给 doXxx
service(ServletRequest, ServletResponse)	        转成 Http 版本再调用上面的 service