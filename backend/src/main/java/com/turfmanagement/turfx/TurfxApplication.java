
package com.turfmanagement.turfx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class TurfxApplication {

	public static void main(String[] args) {
		SpringApplication.run(TurfxApplication.class, args);
	}
}
