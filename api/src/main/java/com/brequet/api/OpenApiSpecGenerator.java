package com.brequet.api;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class OpenApiSpecGenerator {

    public static void main(String[] args) throws Exception {

        try (ConfigurableApplicationContext context = SpringApplication.run(ApiApplication.class)) {
            OpenApiGenerator openApiGenerator = context.getBean(OpenApiGenerator.class);
            String json = openApiGenerator.getOpenApiJson();

            // Read the output directory from system properties, defaulting to "target"
            String outputDir = System.getProperty("openapi.output.dir", "target");
            Path outputPath = Paths.get(outputDir, "openapi.json");

            Files.createDirectories(outputPath.getParent());
            Files.writeString(outputPath, json);

            System.out.println("✅ OpenAPI spec successfully generated at " + outputPath.toAbsolutePath());
        }
    }
}
