package com.supcon.trainPano;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;


@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
@ComponentScan(basePackages="com.supcon.")
public class TrainPanoApplication {

	public static void main(String[] args) {
		
		SpringApplication.run(TrainPanoApplication.class, args);
	}
}
