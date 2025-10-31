# Configuration Swagger/OpenAPI - Documentation complète

Ce projet utilise SpringDoc OpenAPI pour générer automatiquement la documentation Swagger de l'API REST.

## Dépendances

Les versions des dépendances sont gérées dans le POM parent (`pom.xml`):

```xml
<properties>
    <springdoc-openapi.version>2.6.0</springdoc-openapi.version>
    <swagger-annotations.version>2.2.22</swagger-annotations.version>
</properties>
```

Le module `api` utilise les dépendances suivantes (sans spécifier de version):

- `springdoc-openapi-starter-webmvc-ui` : Interface Swagger UI et génération automatique de la documentation
- `swagger-annotations` : Annotations pour enrichir la documentation

## Configuration

La configuration SpringDoc est définie dans `application.yaml`:

```yaml
springdoc:
  api-docs:
    path: /api-docs                       # Chemin pour accéder au JSON OpenAPI
    enabled: true
  swagger-ui:
    path: /swagger-ui.html                # Chemin pour accéder à l'interface Swagger UI
    enabled: true
    operations-sorter: alpha              # Trier les opérations par ordre alphabétique
    tags-sorter: alpha                    # Trier les tags par ordre alphabétique
  show-actuator: false
  default-consumes-media-type: application/json
  default-produces-media-type: application/json
```

## Accès à la documentation

Une fois l'application démarrée sur le port 10325:

### Interface Swagger UI
- **URL principale**: http://localhost:10325/swagger-ui.html
- **URL alternative**: http://localhost:10325/swagger-ui/index.html
- **Redirection depuis racine**: http://localhost:10325/

### Spécifications OpenAPI

#### Format JSON
- **URL principale**: http://localhost:10325/api-docs
- **URL alternative**: http://localhost:10325/openapi.json (redirection)

#### Format YAML
- **URL**: http://localhost:10325/api-docs.yaml

### Téléchargement des spécifications

#### Avec curl (Linux/Mac/Git Bash)
```bash
# Télécharger en JSON
curl http://localhost:10325/api-docs -o openapi-spec.json

# Télécharger en YAML
curl http://localhost:10325/api-docs.yaml -o openapi-spec.yaml
```

#### Avec PowerShell (Windows)
```powershell
# Télécharger en JSON
Invoke-WebRequest -Uri http://localhost:10325/api-docs -OutFile openapi-spec.json

# Télécharger en YAML
Invoke-WebRequest -Uri http://localhost:10325/api-docs.yaml -OutFile openapi-spec.yaml
```

#### Avec wget
```bash
wget http://localhost:10325/api-docs -O openapi-spec.json
```

#### Directement dans le navigateur
Ouvrez simplement http://localhost:10325/api-docs dans votre navigateur et utilisez "Enregistrer sous" pour sauvegarder le JSON.

### Import dans d'autres outils

Les spécifications peuvent être importées dans :
- **Postman**: Import > Link > `http://localhost:10325/api-docs`
- **Insomnia**: Import/Export > From URL > `http://localhost:10325/api-docs`
- **Autres clients REST**: Utilisez l'URL ou le fichier JSON téléchargé

## Annotations utilisées

### Configuration globale (`OpenApiConfig.java`)

```java
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Car API")
                        .version("1.0.0")
                        .description("API de gestion des voitures")
                        .contact(...)
                        .license(...));
    }
}
```

### Annotations sur les contrôleurs/interfaces

- `@Tag`: Définit un tag pour grouper les endpoints
- `@Operation`: Décrit une opération (endpoint)
- `@ApiResponses` / `@ApiResponse`: Documente les codes de réponse HTTP
- `@Hidden`: Cache un endpoint de la documentation Swagger

### Annotations sur les modèles

- `@Schema`: Documente un modèle de données (classe, record, enum)
- Les propriétés `description`, `example`, `required` enrichissent la documentation

## Exemples d'annotations

### Interface avec HTTP Exchange

```java
@Tag(name = "Car", description = "API de gestion des voitures")
@HttpExchange("/api")
public interface MyApi {
    
    @GetExchange("/cars")
    Car findCar();
}
```

### Interface avec annotations complètes

```java
@Tag(name = "Car", description = "API de gestion des voitures")
public interface MyApi {
    
    @Operation(
        summary = "Rechercher une voiture",
        description = "Retourne les informations d'une voiture"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Voiture trouvée avec succès",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Car.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Voiture non trouvée"
        )
    })
    Car findCar();
}
```

### Record/DTO

```java
@Schema(description = "Représentation d'une voiture")
public record Car(
    @Schema(description = "Type de voiture", example = "SEDAN", required = true)
    CarType carType
) {}
```

### Enum

```java
@Schema(description = "Types de voiture disponibles")
public enum CarType {
    @Schema(description = "Berline")
    SEDAN,
    @Schema(description = "SUV")
    SUV,
    // ...
}
```

## Bonnes pratiques

1. **Centralisation des versions**: Toutes les versions sont définies dans le POM parent
2. **Documentation claire**: Utiliser `description` et `example` pour clarifier l'API
3. **Codes de réponse HTTP**: Documenter tous les codes de réponse possibles
4. **Organisation par tags**: Grouper les endpoints par domaine fonctionnel
5. **Configuration SpringDoc**: Personnaliser l'interface Swagger UI via `application.yaml`
6. **Accès facile**: Utilisez `/api-docs` pour le JSON et `/api-docs.yaml` pour le YAML
7. **Redirection racine**: Le contrôleur `DocumentationController` redirige `/` vers Swagger UI

## Endpoints disponibles

| URL | Description |
|-----|-------------|
| `/` | Redirection vers Swagger UI |
| `/swagger-ui.html` | Interface Swagger UI |
| `/swagger-ui/index.html` | Interface Swagger UI (alternative) |
| `/api-docs` | Spécification OpenAPI (JSON) |
| `/api-docs.yaml` | Spécification OpenAPI (YAML) |
| `/openapi.json` | Redirection vers `/api-docs` |

