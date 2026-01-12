# Desafio Técnico - API de Cupons - TENDA

API REST desenvolvida em Spring Boot para gerenciamento de cupons de desconto.

## Tecnologias

- Java 25
- Spring Boot 4.0.1
- H2 Database (banco em memória)
- Docker
- Swagger/OpenAPI

## Como Executar

### Pré-requisitos

- Docker e Docker Compose instalados

### Subir a aplicação

```bash
docker-compose up --build
```

A aplicação estará disponível em: `http://localhost:8080`

## Acessos

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **H2 Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: (deixe em branco)

## Endpoints Principais

- `POST /coupon` - Criar um novo cupom
- `GET /coupon/{id}` - Buscar cupom por ID
- `DELETE /coupon/{id}` - Deletar cupom (soft delete)

