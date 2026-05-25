package com.gdg.sdg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SdgApplication {

  public static void main(String[] args) {
    SpringApplication.run(SdgApplication.class, args);
  }
}
