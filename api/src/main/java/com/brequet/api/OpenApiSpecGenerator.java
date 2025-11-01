package com.brequet.api;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@RequiredArgsConstructor
public class OpenApiSpecGenerator implements ApplicationRunner {

    final OpenApiGenerator openApiGenerator;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        String json = openApiGenerator.getOpenApiJson();

        String outputDir = System.getProperty("openapi.output.dir",
                Paths.get("api", "target").toString());
        Path outputPath = Paths.get(outputDir, "openapi.json");

        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, json);

        System.out.println("✅ OpenAPI spec successfully generated at " + outputPath.toAbsolutePath());
    }
}
