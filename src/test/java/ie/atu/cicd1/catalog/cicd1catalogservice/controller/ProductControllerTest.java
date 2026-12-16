package ie.atu.cicd1.catalog.cicd1catalogservice.controller;

import ie.atu.cicd1.catalog.cicd1catalogservice.model.Category;
import ie.atu.cicd1.catalog.cicd1catalogservice.model.Product;
import ie.atu.cicd1.catalog.cicd1catalogservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void returnsProductsAsJson() throws Exception {
        BigDecimal price = new BigDecimal("100");
        Product laptop = new Product();
        laptop.setName("Laptop");
        laptop.setPrice(new BigDecimal("799.99"));

        when(productService.getByMinPrice(price))
                .thenReturn(List.of(laptop));

        mockMvc.perform(get("/products/min-price").param("price", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Laptop"));

        verify(productService).getByMinPrice(price);
    }

    @Test
    void missingPriceReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/products/min-price"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void returnsProductsByCategory() throws Exception {
        Product laptop = new Product();
        laptop.setName("Laptop");
        laptop.setCategory(new Category(1L, "Computers"));

        when(productService.getByCategory("Computers"))
                .thenReturn(List.of(laptop));

        mockMvc.perform(get("/products/by-category").param("name", "Computers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[0].category.name").value("Computers"));

        verify(productService).getByCategory("Computers");
    }
}
