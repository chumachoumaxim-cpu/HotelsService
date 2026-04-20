package org.chumachou.hotelsservice.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Конфигурация Swagger / OpenAPI 3.0.
 *
 * <p>Доступные адреса после запуска:
 * <ul>
 *   <li>{@code /swagger-ui.html} — визуальный интерфейс</li>
 *   <li>{@code /api-docs} — спецификация в формате JSON</li>
 *   <li>{@code /api-docs.yaml} — спецификация в формате YAML</li>
 * </ul>
 *
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8092}")
    private int serverPort;

    /**
     * Создаёт бин {@link OpenAPI} с метаданными проекта:
     * заголовком, описанием, контактом, лицензией и ссылкой на JSON-спецификацию.
     */
    @Bean
    public OpenAPI hotelsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hotels Service API")
                        .description("RESTful API для управления отелями — поиск, создание, обогащение данными об удобствах")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Chumachou Maxim")
                                .email("chumachou.maxim@gmail.com"))
                        .license(new License()
                                .name("MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Локальный сервер")))
                .externalDocs(new ExternalDocumentation()
                        .description("OpenAPI JSON-спецификация")
                        .url("http://localhost:" + serverPort + "/api-docs"));
    }
}
