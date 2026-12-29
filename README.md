# Product API

API REST para o gerenciamento de produtos e categorias da aplicação de compras.

## Tecnologias

- Java 21
- Spring Boot 4.2.0 (Web MVC, Data JPA, Validation)
- PostgreSQL com migrations em Flyway
- springdoc-openapi (Swagger UI)
- Lombok
- Maven (wrapper incluído)

## Como executar

### Pré-requisitos

- JDK 21
- PostgreSQL em execução

### Banco de dados

Crie o banco (o schema `products`, as tabelas e as categorias iniciais são criados pelo Flyway):

```sql
CREATE DATABASE dev;
```

A conexão pode ser alterada por variáveis de ambiente:

| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/dev` |
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | `postgres` |

### Subir a aplicação

```bash
./mvnw spring-boot:run
```

No Windows PowerShell, use `.\mvnw.cmd` no lugar de `./mvnw`.

A API fica disponível em `http://localhost:8081`.

## Documentação da API

- Swagger UI: <http://localhost:8081/swagger-ui.html>
- Especificação OpenAPI: <http://localhost:8081/v3/api-docs>

## Testando com o Postman

A collection [`product-api.postman_collection.json`](product-api.postman_collection.json), na raiz do projeto, cobre todos os endpoints e os principais cenários de erro.

1. Suba a aplicação.
2. No Postman, clique em **Import** e selecione o arquivo.
3. Execute a collection inteira no **Collection Runner**, ou as requisições uma a uma seguindo a ordem das pastas.

Os ids criados são salvos em variáveis da collection e reaproveitados nas requisições seguintes, e a pasta `4. Exclusão` remove os dados criados. A URL padrão é `http://localhost:8081` (variável `baseUrl`).

## Endpoints

### Produtos

| Método | Caminho | Descrição |
|---|---|---|
| `GET` | `/products` | Lista os produtos (paginado) |
| `GET` | `/products/category/{categoryId}` | Lista os produtos de uma categoria (paginado) |
| `GET` | `/products/{productIdentifier}` | Busca um produto pelo código identificador |
| `POST` | `/products` | Cadastra um produto |
| `PUT` | `/products/{id}` | Atualiza todos os campos |
| `PATCH` | `/products/{id}` | Atualiza apenas os campos enviados |
| `DELETE` | `/products/{id}` | Exclui um produto |

### Categorias

| Método | Caminho | Descrição |
|---|---|---|
| `GET` | `/categories` | Lista as categorias (paginado) |
| `GET` | `/categories/{id}` | Busca uma categoria |
| `POST` | `/categories` | Cadastra uma categoria |
| `PUT` | `/categories/{id}` | Atualiza uma categoria |
| `PATCH` | `/categories/{id}` | Atualiza apenas os campos enviados |
| `DELETE` | `/categories/{id}` | Exclui uma categoria sem produtos |

As listagens aceitam `page` (começa em 0) e `size` (padrão 10, máximo 100).

### Exemplo de cadastro de produto

```http
POST /products
Content-Type: application/json

{
  "productIdentifier": "TV-001",
  "nome": "Smart TV 50 polegadas",
  "preco": 2499.90,
  "descricao": "Smart TV 4K com Wi-Fi",
  "categoryId": 1
}
```

### Erros

| Status | Situação |
|---|---|
| `400` | Dados ou parâmetros inválidos |
| `404` | Produto ou categoria não encontrado |
| `409` | Código de produto já cadastrado ou categoria com produtos |

## Testes

```bash
./mvnw test
```

O teste de inicialização da aplicação precisa do PostgreSQL em execução.

## Estrutura

```
src/main/java/com/victorgabdev/product_api
├── config       # Configuração do OpenAPI
├── controller   # Endpoints REST
├── dto          # Objetos de entrada e saída
├── exception    # Exceções e tratamento de erros
├── model        # Entidades JPA
├── repository   # Acesso a dados
└── service      # Regras de negócio
src/main/resources/db/migration   # Migrations do Flyway
```

## Contribuição

- Commits no padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/)
- Branches no padrão [Conventional Branch](https://conventionalbranch.org/), criadas a partir da `main`
