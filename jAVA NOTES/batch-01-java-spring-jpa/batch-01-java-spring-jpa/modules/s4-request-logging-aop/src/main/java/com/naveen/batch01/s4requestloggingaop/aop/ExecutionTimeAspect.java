package com.naveen.batch01.s4requestloggingaop.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Aspect
public class ExecutionTimeAspect {
  private static final Logger log = LoggerFactory.getLogger(ExecutionTimeAspect.class);

  @Around("execution(public * *(..)) && @annotation(org.springframework.stereotype.Service)")
  public Object around(ProceedingJoinPoint pjp) throws Throwable {
    long start = System.currentTimeMillis();
    try {
      return pjp.proceed();
    } finally {
      long took = System.currentTimeMillis() - start;
      log.info("method={} took={}ms", pjp.getSignature(), took);
    }
  }
}
