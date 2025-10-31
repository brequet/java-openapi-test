package com.brequet.api;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;

@SpringBootApplication
public class ApiApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ApiApplication.class, args);
        if (args.length > 0 && args[0].equals("--generate-openapi")) {
            context.close();
        }
    }
}

@Component
class OpenApiWriter implements ApplicationRunner {

    private final OpenApiGenerator openApiGenerator;

    public OpenApiWriter(OpenApiGenerator openApiGenerator) {
        this.openApiGenerator = openApiGenerator;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!args.containsOption("generate-openapi") && args.getNonOptionArgs().stream().noneMatch(arg -> arg.equals("--generate-openapi"))) {
            return;
        }

        String json = openApiGenerator.getOpenApiJson();
        Files.createDirectories(Paths.get("target"));
        Files.writeString(Paths.get("target/openapi.json"), json);
        System.out.println("OpenAPI spec written to target/openapi.json");
    }
}
