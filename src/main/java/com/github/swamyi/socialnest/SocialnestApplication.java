package com.github.swamyi.socialnest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SocialnestApplication {

	public static void main(String[] args) {
		SpringApplication.run(SocialnestApplication.class, args);
	}

}
