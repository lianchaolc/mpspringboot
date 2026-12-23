package com.example.demo_mpv;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.demo_mpv.mapper")
public class DemoMpvApplication {
	public static void main(String[] args) {
		SpringApplication.run(DemoMpvApplication.class, args);
	}
}
