package com.irctc.adminserver;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Admin Server: Provides a web dashboard to monitor the health and logs of all running services
@EnableAdminServer
@SpringBootApplication
public class AdminServerApplication {

	public static void main(String[] args) {
		// Starts the Admin Diagnostics Server
		SpringApplication.run(AdminServerApplication.class, args);
	}

}
