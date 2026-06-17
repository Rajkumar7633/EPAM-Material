package com.naveen.batch01.s4requestloggingaop.config;

import com.naveen.batch01.s4requestloggingaop.aop.ExecutionTimeAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AopAutoConfiguration {
  @Bean
  public ExecutionTimeAspect executionTimeAspect() {
    return new ExecutionTimeAspect();
  }
}
