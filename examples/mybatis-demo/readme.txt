项目结构是什么？
mybatis-demo/
├── pom.xml
├── src/main/java/com/example/
│   ├── Employee.java           <-数据模型
│   └── Main.java               <-执行流程
└── src/main/resources/
    ├── mybatis-config.xml      <-JDBC和Mapper文件配置
    └── mapper/
        └── EmployeeMapper.xml  <-SQL配置

如何执行？
mvn compile exec:java -Dexec.mainClass="com.example.Main"

MyBatis是什么？
JDBC 的封装框架，把 SQL 写在 XML 里，结果自动映射为 Java 对象。

为什么需要MyBatis？
JDBC 需要手动管理连接、手动拼 SQL、手动映射结果集、手动关闭资源。
MyBatis 把这些重复劳动自动化。

如何实现？
config配置文件指定数据源 → Mapper XML 写 SQL → Mapper接口声明方法
→ getMapper动态代理生成实现类 → 执行SQL并自动映射结果。

什么是动态代理?
给定一个接口，JVM 在运行时自动生成一个实现该接口的代理类，
这个代理类把所有方法调用都转发到 InvocationHandler.invoke() 中统一处理。
告诉 JVM："我要一个实现了 UserService 接口的代理对象，所有方法调用都交给 handler 处理。"

// JVM 运行时自动生成的代理类
public final class $Proxy0 extends Proxy implements UserService {

    // 持有你写的拦截器
    private InvocationHandler handler;

    // 重写了接口的 save 方法
    @Override
    public void save() {
        // 1. 获取 save 方法的 Method 对象
        Method method = UserService.class.getMethod("save");

        // 2. 把方法名、参数全部交给 handler.invoke()
        handler.invoke(this, method, null);
    }
}

// 增强逻辑在这里
InvocationHandler handler = new InvocationHandler() {
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        System.out.println("前置增强");       // ← 代理类调用前执行
        Object result = method.invoke(target, args);  // ← 调原始方法
        System.out.println("后置增强");       // ← 代理类调用后执行
        return result;
    }
};

反射是什么？
反射只需方法的字符串名，就能在运行时找到它并执行。

注释如何通过反射实现？
// 1. 定义注解，保留到运行时
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Log {
    String value() default ""; // @Log括号里的字
}

// 2. 使用注解
public class UserService {
    @Log("保存用户")
    public void save() {
        System.out.println("执行保存用户");
    }
}

// 3. 运行时通过反射读取注解
public class Main {
    public static void main(String[] args) throws Exception {
        UserService service = new UserService();

        // 反射获取 save 方法对象
        Method method = UserService.class.getMethod("save");

        // 从方法上读取 @Log 注解
        Log log = method.getAnnotation(Log.class);

        // 拿到注解的值
        String value = log.value();  // "保存用户"

        // 根据注解值执行逻辑
        System.out.println("开始执行：" + value);
        method.invoke(service);       // 反射执行 save 方法
        System.out.println("执行完毕");
    }
}