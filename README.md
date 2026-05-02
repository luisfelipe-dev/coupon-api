# Coupon API

## Tecnologias

- Java 21
- Spring Boot 3.4
- Spring Data JPA
- H2 Database (in-memory)
- Lombok
- Springdoc OpenAPI (Swagger)
- JaCoCo (cobertura de testes)
- Docker + Docker Compose


## Como Rodar

### Localmente (Maven)

```bash
./mvnw spring-boot:run
```

### Com Docker Compose

```bash
docker-compose up --build
```

## Endpoints

| Método | Rota           | Descrição                  | Status   |
|--------|----------------|----------------------------|----------|
| POST   | /coupon        | Cria um cupom              | 201      |
| GET    | /coupon/{id}   | Busca cupom por ID         | 200      |
| DELETE | /coupon/{id}   | Deleta cupom (soft delete) | 204      |

## Links Úteis (após subir a aplicação)

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **API Docs:** http://localhost:8080/api-docs
- **H2 Console:** http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:coupondb`
  - Usuário: `sa`
  - Senha: *(vazia)*

## Testes

```bash
./mvnw test
```

Relatório de cobertura gerado em: `target/site/jacoco/index.html`
