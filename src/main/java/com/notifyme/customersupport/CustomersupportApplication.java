package com.notifyme.customersupport;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
public class CustomersupportApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomersupportApplication.class, args);
	}

	@Bean
	CommandLineRunner init(@org.springframework.beans.factory.annotation.Value("${file.upload-dir}") String uploadDir) {
		return args -> {
			Path uploadPath = Path.of(uploadDir);
			if (!Files.exists(uploadPath)) {
				Files.createDirectories(uploadPath);
			}
			System.out.println("Upload directory initialized at: " + uploadPath.toAbsolutePath());
		};
	}
}


