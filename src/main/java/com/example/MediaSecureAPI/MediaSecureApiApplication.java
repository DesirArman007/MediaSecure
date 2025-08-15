package com.example.MediaSecureAPI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MediaSecureApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(MediaSecureApiApplication.class, args);
	}

}
