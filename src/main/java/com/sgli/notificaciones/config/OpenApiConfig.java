package com.sgli.notificaciones.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    // En Render, definir la variable de entorno APP_URL con la URL publica del
    // servicio, ej: https://ms-notificaciones-qme2.onrender.com
    // En local, si no se define, usa localhost como antes.
    @Value("${APP_URL:http://localhost:8089}")
    private String appUrl;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MS Notificaciones")
                        .description("Alertas operacionales — SGLI Sistema de Gestión de Lubricación Industrial")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipo SGLI")
                                .email("sgli@carozzi.cl")))
                .servers(List.of(
                        new Server()
                                .url(appUrl)
                                .description("Servidor activo")));
    }
}
