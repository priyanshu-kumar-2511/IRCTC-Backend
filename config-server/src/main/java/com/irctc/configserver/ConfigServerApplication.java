package com.irctc.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

// Config Server: Stores and serves configurations for all other microservices
@EnableConfigServer
@SpringBootApplication
public class ConfigServerApplication {

	public static void main(String[] args) {
		// Starts the Central Config Server application
		SpringApplication.run(ConfigServerApplication.class, args);
	}

}
