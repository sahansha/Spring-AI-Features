# SpringEcom

A Spring Boot e-commerce backend with product and order management, plus AI features powered by OpenAI: product description and image generation, and a RAG-based customer-service chatbot backed by PostgreSQL + pgvector.

## Features

- **Product management**: create, read, update, delete, and keyword search, with image upload and retrieval
- **Order management**: place orders (stock is decremented automatically) and list all orders
- **AI product description**: generate a description from a product name and category
- **AI product image**: generate a product image with an OpenAI image model
- **RAG chatbot**: answers customer questions using product and order data retrieved from a pgvector store
- **Vector store sync**: product and order data are embedded and kept up to date when products are added or orders are placed

## Tech Stack

| Component       | Technology                                     |
| --------------- | ---------------------------------------------- |
| Language        | Java 17                                        |
| Framework       | Spring Boot 4.1.1                              |
| AI              | Spring AI 2.0.1 (OpenAI chat, image, embeddings) |
| Persistence     | Spring Data JPA / Hibernate                    |
| Database        | PostgreSQL 16 with pgvector                    |
| Build           | Apache Maven (wrapper included)                |
| Local infra     | Docker Compose                                 |
| Other           | Project Lombok                                 |

## Architecture

Layered monolith:

```
controller  ->  service  ->  repo (Spring Data JPA)  ->  PostgreSQL
                   |
                   +--> Spring AI (OpenAI chat / image / embeddings)
                   +--> PgVectorStore (semantic search for the chatbot)
```

## Project Structure

```
SpringEcom
├── docker-compose.yml                 # PostgreSQL + pgvector
├── pom.xml
└── src/main
    ├── java/com/sahansha/SpringEcom
    │   ├── SpringEcomApplication.java
    │   ├── config/ChatClientConfig.java
    │   ├── controller/                # ProductController, OrderController, ChatBotController
    │   ├── service/                   # ProductService, OrderService, ChatBotService, AiImageGenService
    │   ├── repo/                      # ProductRepo, OrderRepo
    │   └── model/                     # Product, Order, OrderItem
    │       └── dto/                   # OrderRequest, OrderResponse, OrderItemRequest, OrderItemResponse
    └── resources
        ├── application.properties
        ├── init/schema.sql            # pgvector extension + vector_store table (HNSW index)
        ├── insert-data                # Optional sample product data
        └── prompts/chatbot-rag-prompt.st
```

## Prerequisites

- JDK 17+
- Docker (for the PostgreSQL/pgvector container)
- An OpenAI API key

## Getting Started

### 1. Clone the repository

```bash
git clone git@github.com:sahansha/Spring-AI-Features.git
cd SpringEcom
```

### 2. Configure your OpenAI API key

The key is read from the `API_KEY` environment variable (see `spring.ai.openai.api-key=${API_KEY}` in `application.properties`).

Option A: create a `.env` file in the project root (it is git-ignored):

```
API_KEY=your-openai-api-key
```

Option B: export it in your shell:

```bash
# macOS / Linux
export API_KEY=your-openai-api-key

# Windows (PowerShell)
$env:API_KEY="your-openai-api-key"
```

> **Never commit your API key.** `.env` is listed in `.gitignore`.

### 3. Start the database

```bash
docker compose up -d
```

This starts `pgvector/pgvector:pg16` on port `5432` with database `ecom`. Spring Boot's Docker Compose support (`spring-boot-docker-compose`) connects to it automatically, so no datasource settings are needed. On startup, `schema.sql` enables the `vector` extension and creates the `vector_store` table.

> The credentials in `docker-compose.yml` are for local development only. Change them for any shared or deployed environment.

### 4. Run the application

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080`.

### 5. (Optional) Load sample data

`src/main/resources/insert-data` contains sample `INSERT` statements for the `product` table. Run it against the `ecom` database after the first start, once Hibernate has created the tables.

## API Reference

### Products

| Method | Endpoint                          | Description                                        |
| ------ | --------------------------------- | -------------------------------------------------- |
| GET    | `/api/products`                   | List all products                                  |
| GET    | `/api/product/{id}`               | Get a product by ID                                |
| GET    | `/api/product/{productId}/image`  | Get a product's image                              |
| GET    | `/api/products/search?keyword=xyz`| Search products by keyword                         |
| POST   | `/api/product`                    | Add a product (multipart: `product`, `imageFile`)  |
| PUT    | `/api/product/{id}`               | Update a product (multipart: `product`, `imageFile`) |
| DELETE | `/api/product/{id}`               | Delete a product                                   |

### AI

| Method | Endpoint                          | Description                                              |
| ------ | --------------------------------- | -------------------------------------------------------- |
| POST   | `/api/product/generate-description` | Params: `name`, `category`. Returns generated text    |
| POST   | `/api/product/generate-image`     | Params: `name`, `category`, `description`. Returns image bytes |
| GET    | `/api/chat/ask?message=...`       | Ask the RAG chatbot a question                           |

### Orders

| Method | Endpoint             | Description                                  |
| ------ | -------------------- | -------------------------------------------- |
| POST   | `/api/orders/place`  | Place an order                               |
| GET    | `/api/orders`        | List all orders                              |

Example order request:

```json
{
  "customerName": "Jane Doe",
  "email": "jane@example.com",
  "items": [
    { "productId": 1, "quantity": 2 }
  ]
}
```

## Configuration

Key settings in `src/main/resources/application.properties`:

| Property                                     | Value                    |
| -------------------------------------------- | ------------------------ |
| `spring.ai.openai.api-key`                   | `${API_KEY}`             |
| `spring.ai.openai.chat.options.model`        | `gpt-4o`                 |
| `spring.ai.openai.image.options.model`       | `gpt-image-1-mini`       |
| `spring.ai.openai.embedding.options.model`   | `text-embedding-ada-002` |
| `spring.jpa.hibernate.ddl-auto`              | `update`                 |
| `spring.servlet.multipart.max-file-size`     | `100MB`                  |

The vector store uses 1536-dimension embeddings. If you change the embedding model, make sure the `VECTOR(1536)` column in `schema.sql` still matches.

## Running Tests

```bash
./mvnw test
```

## Notes

- Controllers use `@CrossOrigin`, so a separate frontend (for example React) can call the API during development.
- Order placement updates product stock and re-indexes the product in the vector store so the chatbot sees current stock.

## License

Add a license of your choice (for example MIT) before publishing.
