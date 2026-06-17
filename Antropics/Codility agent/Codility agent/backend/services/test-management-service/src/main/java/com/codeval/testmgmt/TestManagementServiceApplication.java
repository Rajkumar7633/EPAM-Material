package com.codeval.testmgmt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.codeval.testmgmt", "com.codeval.testmanagement"})
public class TestManagementServiceApplication {
  public static void main(String[] args) {
    SpringApplication.run(TestManagementServiceApplication.class, args);
  }
}
