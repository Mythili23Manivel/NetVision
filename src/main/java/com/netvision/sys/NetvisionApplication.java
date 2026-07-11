package com.netvision.sys;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class to bootstrap the NetVision Smart Network Device Management System.
 * Automatically enables Auto-Configuration and runs component scanning across the subpackages.
 */
@SpringBootApplication
public class NetvisionApplication {

	/**
	 * Main execution entry point.
	 *
	 * @param args Application command line arguments.
	 */
	public static void main(String[] args) {
		SpringApplication.run(NetvisionApplication.class, args);
	}

}
