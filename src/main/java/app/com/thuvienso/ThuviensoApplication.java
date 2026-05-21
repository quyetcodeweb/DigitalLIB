package app.com.thuvienso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ThuviensoApplication {

	public static void main(String[] args) {
		SpringApplication.run(ThuviensoApplication.class, args);
	}

	// Dữ liệu mẫu được quản lý bởi Liquibase thay vì CommandLineRunner
	// Xem: src/main/resources/db/changelog/
}
