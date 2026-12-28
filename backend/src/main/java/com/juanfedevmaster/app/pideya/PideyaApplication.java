package com.juanfedevmaster.app.pideya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PideyaApplication {

	public static void main(String[] args) {
		SpringApplication.run(PideyaApplication.class, args);
	}

}
