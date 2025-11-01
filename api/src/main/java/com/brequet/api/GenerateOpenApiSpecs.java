package com.brequet.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class GenerateOpenApiSpecs {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(GenerateOpenApiSpecs.class, args);
        //context.close();
    }

}
