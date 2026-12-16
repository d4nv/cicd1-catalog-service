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

## Lab 9 – Mockito and MockMvc

This lab adds automated tests to the Catalog service. There are two kinds of tests:

- `ProductServiceTest` uses Mockito. It tests the real `ProductService`, but `ProductRepository` and `CategoryRepository` are replaced with mocks.
- `ProductControllerTest` uses MockMvc. It sends fake HTTP requests to `ProductController` through Spring MVC, and `ProductService` is replaced with a mock bean (`@MockitoBean`).

Neither test needs a running server or the H2 database.

### How to run the tests

From the project folder:

    ./mvnw test

On Windows:

    mvnw.cmd test

In IntelliJ you can also click the green arrow beside `ProductServiceTest` or `ProductControllerTest`.

All 8 new tests pass (4 Mockito + 4 MockMvc). The existing `contextLoads` test also passes, so 9 tests in total.

### Differences from the lab sheet

- My method names are different from the sheet: `getByMinPrice`, `create`, `getByCategory` in the service and `findByMinPrice` in the repository, so the tests use these names.
- When the category doesn't exist, my service throws a `ResponseStatusException` with 404 NOT_FOUND, not 400. So `rejectsUnknownCategory` checks for `HttpStatus.NOT_FOUND`.
- My `POST /products` has no `@ResponseStatus(CREATED)`, so it returns 200 OK instead of 201. `createsProductReturnsCreated` checks for `status().isOk()`.
- The project uses Spring Boot 4.1.1, so the controller test uses `@MockitoBean` and `@WebMvcTest` from `org.springframework.boot.webmvc.test.autoconfigure`.

### Reflection

1. **What is the difference between `@Mock` and `@MockitoBean` (or `@MockBean`)?**
   `@Mock` is plain Mockito. It just makes a fake object, and `@InjectMocks` passes it into the class being tested by hand. `@MockitoBean` is from Spring. It puts the mock into the Spring application context, so the controller gets the mock instead of the real service.

2. **Why does `ProductServiceTest` mock two repositories?**
   `ProductService` uses both `ProductRepository` and `CategoryRepository`. When a product is created it first looks up the category, so the category repository has to be mocked too.

3. **Why would an HTTP 200 assertion alone be insufficient for the minimum-price endpoint?**
   A 200 only means the request worked. The endpoint could still return the wrong products or an empty list. Checking the JSON (like `$[0].name`) and verifying the service was called with the right price shows the right data came back.

4. **Why does the unknown-category test verify that `save()` is never called?**
   Throwing the exception isn't enough. If the service saved the product first and then threw the error, the exception would still happen but a bad product would be in the database. `verify(repository, never()).save(...)` checks that nothing was saved.

5. **Would these tests detect an incorrect JPQL JOIN in `ProductRepository`? What type of test would be needed?**
   No. The repositories are mocked, so the JPQL queries never actually run. We would need a repository/JPA integration test, for example with `@DataJpaTest` and the H2 database, which runs the real query and checks the results.
