package com.banking.account.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class AuditAspect {

    @Before("execution(* com.banking.account.service.*.*(..))")
    public void logBefore(JoinPoint jp) {
        log.info("Calling: {}.{}",
                jp.getSignature().getDeclaringType().getSimpleName(),
                jp.getSignature().getName());
    }

    @AfterReturning(
            pointcut = "execution(* com.banking.account.service.*.*(..))",
            returning = "result")
    public void logAfter(JoinPoint jp, Object result) {
        log.info("Completed: {}.{}",
                jp.getSignature().getDeclaringType().getSimpleName(),
                jp.getSignature().getName());
    }
}
