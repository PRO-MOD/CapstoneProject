package com.aurionpro.config;

import java.util.List;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;





@Configuration
public class OpenAPIConfig {
	  @Bean
	  public OpenAPI baseOpenAPI() {
	    return new OpenAPI()
	        .info(new Info()
	            .title("Payment and payroll Application ")
	            .version("v1.0.0")
	            .description("PayRoll APP.")
	            .contact(new Contact().name("Your Team").email("pramodgarhwaljii@gmail.com")))
	        .servers(List.of(
	            new Server().url("http://localhost:8080").description("Local")
	        ));
	  }
}
