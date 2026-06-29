package com.irctc.eurekaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

// Eureka Server: Acts as a service registry (phonebook) so microservices can find each other
@EnableEurekaServer
@SpringBootApplication
public class EurekaServerApplication {

	public static void main(String[] args) {
		// Starts the Service Discovery Server
		SpringApplication.run(EurekaServerApplication.class, args);
	}

}
