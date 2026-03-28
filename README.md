# Chat Service

![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.6-brightgreen?logo=springboot)
![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Port](https://img.shields.io/badge/port-8090-blue)
![WebSocket](https://img.shields.io/badge/WebSocket-STOMP-informational)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

Real-time messaging microservice. Provides REST API for conversation management and WebSocket (STOMP over SockJS) for live message delivery.

## Table of Contents

- [Overview](#overview)
- [REST API](#rest-api)
- [WebSocket](#websocket)
- [Configuration](#configuration)
- [Running Locally](#running-locally)

## Overview

| Property | Value |
|---|---|
| Port | **8090** |
| Database | PostgreSQL (`chatdb`, port 5438) |
| Migrations | Flyway |
| WebSocket | STOMP over SockJS at `/ws` |
| Swagger UI | `http://localhost:8090/swagger-ui.html` |
| API Docs | `http://localhost:8090/v3/api-docs` |
| Prometheus | `http://localhost:8090/actuator/prometheus` |

## REST API

All endpoints require the `X-User-Id` header injected by the API Gateway from the JWT token.

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/chat/conversations` | List all conversations for the current user |
| `POST` | `/api/chat/conversations?recipientId=` | Get or create a conversation with recipient |
| `GET` | `/api/chat/conversations/{id}` | Get a single conversation by ID |
| `GET` | `/api/chat/conversations/{id}/messages` | Paginated message history (`page`, `size` params; default 0 / 30) |
| `POST` | `/api/chat/conversations/{id}/messages` | Send a message (also pushed via WebSocket) |
| `PATCH` | `/api/chat/conversations/{id}/read` | Mark all messages in conversation as read |

## WebSocket

The service uses STOMP over SockJS for real-time message delivery.

- **Connect:** `ws://localhost:8090/ws` (or via API Gateway at `ws://localhost:8080/ws`)
- **Subscribe:** `/topic/conversation/{id}` — receive new `MessageDto` objects in real-time

New messages sent via `POST /api/chat/conversations/{id}/messages` are automatically pushed to all active WebSocket subscribers of that conversation.

## Configuration

| Property | Default | Description |
|---|---|---|
| `server.port` | `8090` | Service port |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5438/chatdb` | Database URL |
| `spring.datasource.username` | `chatuser` | Database user |
| `spring.datasource.password` | `chatpass` | Database password |
| `spring.jpa.hibernate.ddl-auto` | `none` | Schema managed by Flyway |

## Running Locally

**Prerequisites:** PostgreSQL on port 5438 with database `chatdb`.

Start via Docker Compose (recommended):

```bash
cd ../LaborExchange_init
docker compose up postgres-chat -d
```

Then run the service:

```bash
./gradlew bootRun
```

Swagger UI available at: http://localhost:8090/swagger-ui.html
