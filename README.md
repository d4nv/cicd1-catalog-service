# Catalog Service – JPQL & JPA Relationships

Spring Boot catalog service using Spring Data JPA with an H2 file database (port 8081).

## What was added
- `Category` entity, and a `@ManyToOne` relationship from `Product` to `Category` (`category_id` foreign key)
- `CategoryRepository`
- JPQL queries in `ProductRepository`:
    - `findByMinPrice`: products with price >= a given value
    - `findByCategoryName`: products in a category, using `JOIN p.category c`
- `CreateProductRequest` DTO so POST takes a `categoryId`

## Endpoints
| Method | URL | Description |
|---|---|---|
| GET | `/products` | All products |
| GET | `/products/{id}` | One product (404 if not found) |
| POST | `/products` | Create a product: `{"name":"Laptop","price":999.99,"categoryId":1}` |
| GET | `/products/min-price?price=500` | Products with price >= 500 |
| GET | `/products/by-category?name=Electronics` | Products in a category |

## Testing
1. Run the app, then open `http://localhost:8081/h2-console` (JDBC URL `jdbc:h2:file:./data/catalogdb`, user `sa`).
2. Insert a category: `INSERT INTO category (name) VALUES ('Electronics');`
3. Add products and call the endpoints above. The min-price and by-category endpoints return only the matching products, with their category included.

## Lab 9 - Mockito and MockMvc Testing

### Running the tests
- In IntelliJ: click the green play icon beside `ProductServiceTest` or `ProductControllerTest`, or open the **Maven** tool window → **Lifecycle** → **test**.
- From the terminal: `.\mvnw test` (or `mvn test`).

### Reflection questions

1. **What is the difference between `@Mock` and `@MockitoBean`?**
   `@Mock` is plain Mockito for a unit test with no Spring context (used in `ProductServiceTest`). `@MockitoBean` registers a mock inside the Spring test context so Spring injects it into the controller during `@WebMvcTest` (used in `ProductControllerTest`).

2. **Why does `ProductServiceTest` mock two repositories?**
   `ProductService` depends on both `ProductRepository` and `CategoryRepository`. Creating a product checks `CategoryRepository` first and then saves through `ProductRepository`, so both have to be mocked to test the service without a database.

3. **Why would an HTTP 200 assertion alone be insufficient for the minimum-price endpoint?**
   Getting a 200 only proves the request didn't fail — it could still return an empty list, wrong fields, or the wrong products. Checking `jsonPath` and verifying the service call confirms the price parameter was passed properly and the expected JSON came back.

4. **Why does the unknown-category test verify that `save()` is never called?**
   When a category doesn't exist, `create()` should fail immediately and throw an exception. Verifying `never().save(...)` proves the service doesn't accidentally store a product with an invalid category.

5. **Would these tests detect an incorrect JPQL JOIN in `ProductRepository`? What type of test would be needed?**
   No, because `ProductRepository` is mocked so the JPQL query never actually runs. You would need a JPA integration test (such as `@DataJpaTest`) running against a real test database like H2 to catch a broken JPQL JOIN.