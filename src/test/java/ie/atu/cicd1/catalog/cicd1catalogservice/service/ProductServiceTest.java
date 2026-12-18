package ie.atu.cicd1.catalog.cicd1catalogservice.service;

import ie.atu.cicd1.catalog.cicd1catalogservice.model.Category;
import ie.atu.cicd1.catalog.cicd1catalogservice.model.CategoryRepository;
import ie.atu.cicd1.catalog.cicd1catalogservice.model.CreateProductRequest;
import ie.atu.cicd1.catalog.cicd1catalogservice.model.Product;
import ie.atu.cicd1.catalog.cicd1catalogservice.model.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void returnsProductsAboveMinimumPrice() {
        BigDecimal price = new BigDecimal("100");
        Product laptop = new Product();
        laptop.setName("Laptop");
        laptop.setPrice(new BigDecimal("799.99"));

        when(productRepository.findByMinPrice(price))
                .thenReturn(List.of(laptop));

        List<Product> result = productService.getByMinPrice(price);

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
        verify(productRepository).findByMinPrice(price);
    }

    @Test
    void returnsEmptyListWhenNoProductsQualify() {
        BigDecimal price = new BigDecimal("5000");

        when(productRepository.findByMinPrice(price))
                .thenReturn(List.of());

        List<Product> result = productService.getByMinPrice(price);

        assertTrue(result.isEmpty());
        verify(productRepository).findByMinPrice(price);
    }

    @Test
    void createsProductWithExistingCategory() {
        Category category = new Category();
        category.setId(2L);
        category.setName("Accessories");
        CreateProductRequest request = new CreateProductRequest(
                "Keyboard", new BigDecimal("79.99"), 2L);

        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.create(request);

        assertEquals("Keyboard", result.getName());
        assertEquals(new BigDecimal("79.99"), result.getPrice());
        assertSame(category, result.getCategory());
        verify(categoryRepository).findById(2L);
        verify(productRepository).save(result);
    }

    @Test
    void rejectsUnknownCategory() {
        CreateProductRequest request = new CreateProductRequest(
                "Keyboard", new BigDecimal("79.99"), 999999L);

        when(categoryRepository.findById(999999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.create(request));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(categoryRepository).findById(999999L);
        verify(productRepository, never()).save(any(Product.class));
    }
}