package com.irctc.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// API Gateway: Single entry point that routes client requests to downstream microservices
@SpringBootApplication
public class ApiGatewayApplication {

	public static void main(String[] args) {
		// Starts the API Gateway Router application
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

}
