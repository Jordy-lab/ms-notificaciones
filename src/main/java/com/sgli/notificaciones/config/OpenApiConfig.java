package com.sgli.notificaciones.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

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
                                .url("http://localhost:8089")
                                .description("Servidor local")));
    }
}
