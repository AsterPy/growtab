package com.mylian.growtab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GrowtabApplication {

	public static void main(String[] args) {
		SpringApplication.run(GrowtabApplication.class, args);
	}

}
