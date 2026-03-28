package com.vlz.laborexchange_chatservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Chat Service API")
                        .version("1.0.0")
                        .description("""
                                Provides real-time messaging between jobseekers and employers.

                                **REST endpoints** (require JWT via API Gateway):
                                - `GET /api/chat/conversations` — list all conversations for current user
                                - `POST /api/chat/conversations?recipientId=` — get or create conversation with recipient
                                - `GET /api/chat/conversations/{id}` — get conversation by ID
                                - `GET /api/chat/conversations/{id}/messages` — paginated message history (default page=0, size=30)
                                - `POST /api/chat/conversations/{id}/messages` — send message (also pushed via WebSocket)
                                - `PATCH /api/chat/conversations/{id}/read` — mark all messages as read

                                **WebSocket** (STOMP over SockJS):
                                - Connect: `ws://localhost:8090/ws`
                                - Subscribe: `/topic/conversation/{id}` — receive new messages in real-time

                                All REST endpoints read `X-User-Id` header injected by the API Gateway from the JWT token.
                                """)
                        .license(new License().name("MIT")))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token obtained via POST /api/auth/login")))
                .servers(List.of(
                        new Server().url("http://localhost:8090").description("Direct"),
                        new Server().url("http://localhost:8080").description("Via API Gateway")))
                .tags(List.of(
                        new Tag().name("Chat").description("Conversation and messaging operations")));
    }
}
