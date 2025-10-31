# Flattened Codebase

Total files: 12

## Table of Contents

1. [.\api\pom.xml](#file-1)
2. [.\api\src\main\java\com\brequet\api\ApiApplication.java](#file-2)
3. [.\api\src\main\java\com\brequet\api\OpenApiGenerator.java](#file-3)
4. [.\api\src\main\java\com\brequet\api\config\OpenApiConfig.java](#file-4)
5. [.\api\src\main\java\com\brequet\api\contract\MyApi.java](#file-5)
6. [.\api\src\main\java\com\brequet\api\controller\CarController.java](#file-6)
7. [.\api\src\main\java\com\brequet\api\controller\DocumentationController.java](#file-7)
8. [.\api\src\main\java\com\brequet\api\enums\CarType.java](#file-8)
9. [.\api\src\main\java\com\brequet\api\to\Car.java](#file-9)
10. [.\api\src\main\resources\application.yaml](#file-10)
11. [.\api\src\test\java\com\brequet\api\ApiApplicationTests.java](#file-11)
12. [.\pom.xml](#file-12)

## File 1: .\api\pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.brequet</groupId>
        <artifactId>java-openapi-test</artifactId>
        <version>${revision}</version>
    </parent>

    <artifactId>api</artifactId>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>



        <!-- SpringDoc OpenAPI UI pour Swagger -->
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        </dependency>

        <!-- Swagger Annotations -->
        <dependency>
            <groupId>io.swagger.core.v3</groupId>
            <artifactId>swagger-annotations</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
    </dependencies>

</project>
```

## File 2: .\api\src\main\java\com\brequet\api\ApiApplication.java

```java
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
```

## File 3: .\api\src\main\java\com\brequet\api\OpenApiGenerator.java

```java
package com.brequet.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.models.OpenAPI;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.customizers.SpringDocCustomizers;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.providers.SpringDocProviders;
import org.springdoc.core.service.AbstractRequestService;
import org.springdoc.core.service.GenericResponseService;
import org.springdoc.core.service.OpenAPIService;
import org.springdoc.core.service.OperationService;
import org.springdoc.webmvc.api.OpenApiResource;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
public class OpenApiGenerator extends OpenApiResource {

    public OpenApiGenerator(ObjectFactory<OpenAPIService> openAPIBuilderObjectFactory, AbstractRequestService requestBuilder, GenericResponseService responseBuilder, OperationService operationParser, SpringDocConfigProperties springDocConfigProperties, SpringDocProviders springDocProviders, SpringDocCustomizers springDocCustomizers) {
        super(openAPIBuilderObjectFactory, requestBuilder, responseBuilder, operationParser, springDocConfigProperties, springDocProviders, springDocCustomizers);
    }

    @Override
    protected String getServerUrl(HttpServletRequest request, String apiDocsUrl) {
        return "";
    }

    public String getOpenApiJson() throws JsonProcessingException {
        OpenAPI openApi = getOpenApi("", Locale.getDefault());
        var json = writeJsonValue(openApi);
        return new String(json, StandardCharsets.UTF_8);
    }
}
```

## File 4: .\api\src\main\java\com\brequet\api\config\OpenApiConfig.java

```java
package com.brequet.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Car API")
                        .version("1.0.0")
                        .description("API de gestion des voitures")
                        .contact(new Contact()
                                .name("Brequet API Team")
                                .email("api@brequet.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}

```

## File 5: .\api\src\main\java\com\brequet\api\contract\MyApi.java

```java
package com.brequet.api.contract;

import com.brequet.api.to.Car;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@Tag(name = "Car", description = "API de gestion des voitures")
@HttpExchange("/api")
public interface MyApi {

        @GetExchange("/cars")
    Car findCar();
}
```

## File 6: .\api\src\main\java\com\brequet\api\controller\CarController.java

```java
package com.brequet.api.controller;

import com.brequet.api.contract.MyApi;
import com.brequet.api.enums.CarType;
import com.brequet.api.to.Car;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CarController implements MyApi {

    @Override
    public Car findCar() {
        return new Car(CarType.SEDAN);
    }
}

```

## File 7: .\api\src\main\java\com\brequet\api\controller\DocumentationController.java

```java

```

## File 8: .\api\src\main\java\com\brequet\api\enums\CarType.java

```java
package com.brequet.api.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Types de voiture disponibles")
public enum CarType {
    @Schema(description = "Berline")
    SEDAN,
    @Schema(description = "SUV")
    SUV,
    @Schema(description = "Compacte")
    HATCHBACK,
    @Schema(description = "Cabriolet")
    CONVERTIBLE,
    @Schema(description = "Coupé")
    COUPE,
    @Schema(description = "Break")
    WAGON,
    @Schema(description = "Monospace")
    VAN,
    @Schema(description = "Pick-up")
    PICKUP_TRUCK
}
```

## File 9: .\api\src\main\java\com\brequet\api\to\Car.java

```java
package com.brequet.api.to;

import com.brequet.api.enums.CarType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Représentation d'une voiture")
public record Car(
        @Schema(description = "Type de voiture", example = "SEDAN", required = true)
        CarType carType
) {
}
```

## File 10: .\api\src\main\resources\application.yaml

```yaml
server:
  port: 10325

```

## File 11: .\api\src\test\java\com\brequet\api\ApiApplicationTests.java

```java
package com.brequet.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
```

## File 12: .\pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.7</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>

    <modules>
        <module>api</module>
    </modules>

    <groupId>com.brequet</groupId>
    <artifactId>java-openapi-test</artifactId>
    <version>${revision}</version>
    <packaging>pom</packaging>

    <properties>
        <revision>1.0-SNAPSHOT</revision>

        <java.version>21</java.version>
        <maven.compiler.source>${java.version}</maven.compiler.source>
        <maven.compiler.target>${java.version}</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

        <!-- OpenAPI/Swagger versions -->
        <springdoc-openapi.version>2.8.13</springdoc-openapi.version>
        <swagger-annotations.version>2.2.40</swagger-annotations.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <!-- SpringDoc OpenAPI UI -->
            <dependency>
                <groupId>org.springdoc</groupId>
                <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
                <version>${springdoc-openapi.version}</version>
            </dependency>

            <!-- Swagger Annotations -->
            <dependency>
                <groupId>io.swagger.core.v3</groupId>
                <artifactId>swagger-annotations</artifactId>
                <version>${swagger-annotations.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
```

