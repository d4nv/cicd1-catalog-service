package ie.atu.cicd1.catalog.cicd1catalogservice.service;

import ie.atu.cicd1.catalog.cicd1catalogservice.model.CategoryRepository;
import ie.atu.cicd1.catalog.cicd1catalogservice.model.Product;
import ie.atu.cicd1.catalog.cicd1catalogservice.model.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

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

        when(repository.findByMinPrice(price))
                .thenReturn(List.of(laptop));

        List<Product> result = productService.getByMinPrice(price);

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
        verify(repository).findByMinPrice(price);
    }

    @Test
    void returnsEmptyListWhenNoProductsQualify() {
        BigDecimal price = new BigDecimal("5000");

        when(repository.findByMinPrice(price))
                .thenReturn(List.of());

        List<Product> result = productService.getByMinPrice(price);

        assertTrue(result.isEmpty());
        verify(repository).findByMinPrice(price);
    }
}
