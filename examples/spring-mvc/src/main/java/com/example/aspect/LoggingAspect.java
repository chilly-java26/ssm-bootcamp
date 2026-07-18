package com.example.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    @Around("execution(* com.example.service.EmployeeService.*(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        System.out.println("[AOP] 事务开始 - " + methodName);

        try {
            Object result = joinPoint.proceed();  // 执行目标方法
            System.out.println("[AOP] 事务提交 - " + methodName);
            return result;
        } catch (Exception e) {
            System.out.println("[AOP] 事务回滚 - " + methodName);
            throw e;
        }
    }
}