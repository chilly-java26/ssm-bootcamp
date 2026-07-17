package com.bootcamp.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * AOP 日志切面
 * 记录 Service 层方法的执行耗时
 * 
 * @Aspect 表示这是一个切面类
 * @Component 表示这是一个 Spring 组件，会被自动扫描
 */
@Aspect
@Component
public class LoggingAspect {

    /**
     * 定义切点：匹配 com.bootcamp.service 包下所有类的所有方法
     * execution(返回值 包名.类名.方法名(参数))
     * * 表示任意返回值
     * .. 表示当前包及其子包
     * *(..) 表示任意方法名和任意参数
     */
    @Pointcut("execution(* com.bootcamp.service..*.*(..))")
    public void serviceLayer() {
        // 切点方法，方法体为空
    }

    /**
     * 环绕通知：在目标方法执行前后执行
     * 
     * @param joinPoint 连接点，可以获取方法签名、参数等信息
     * @return 目标方法的返回值
     * @throws Throwable 目标方法可能抛出的异常
     */
    @Around("serviceLayer()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名（类名.方法名）
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String fullMethodName = className + "." + methodName + "()";
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║ [AOP] 方法开始: " + fullMethodName);
        System.out.println("╚═══════════════════════════════════════╝");
        
        Object result = null;
        try {
            // 执行目标方法
            result = joinPoint.proceed();
            
            // 记录结束时间
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            System.out.println("╔═══════════════════════════════════════╗");
            System.out.println("║ [AOP] 方法结束: " + fullMethodName);
            System.out.println("║ [AOP] 执行耗时: " + duration + " ms");
            System.out.println("╚═══════════════════════════════════════╝");
            
            return result;
            
        } catch (Throwable throwable) {
            // 如果目标方法抛出异常，记录异常信息
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            System.out.println("╔═══════════════════════════════════════╗");
            System.out.println("║ [AOP] 方法异常: " + fullMethodName);
            System.out.println("║ [AOP] 执行耗时: " + duration + " ms");
            System.out.println("║ [AOP] 异常信息: " + throwable.getMessage());
            System.out.println("╚═══════════════════════════════════════╝");
            
            // 重新抛出异常，让事务管理器感知到异常并回滚
            throw throwable;
        }
    }
}
