package com.umang.productcatalogservice2704.controllers;

import com.umang.productcatalogservice2704.dtos.ProductDTO;
import com.umang.productcatalogservice2704.exceptions.ProductNotExistException;
import com.umang.productcatalogservice2704.models.Category;
import com.umang.productcatalogservice2704.models.Product;
import com.umang.productcatalogservice2704.services.IProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean(name = "storageProductService") // MockitoBean is used to create a mock of the IProductService bean
    private IProductService productService;
    @Autowired
    private ProductController productController;

    @Test
    void createProduct_Api_Success() throws Exception {
        //ARRANGE
        Category category = new Category("Category 1", "Description 1");
        Product product = new Product("Product 1", "Description 1", 10.0, "imageUrl1", category);
        ProductDTO productDTO = product.toProductDto();
        when(productService.createProduct(any(Product.class))).thenReturn(product);

        String requestBody = objectMapper.writeValueAsString(productDTO);
        String expectedResponse = objectMapper.writeValueAsString(productDTO);

        //ACT and ASSERT
        MvcResult result = mockMvc.perform(post("/products")
                        .contentType("application/json")
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResponse))
                .andExpect(r -> assertEquals(expectedResponse, r.getResponse().getContentAsString()))
                .andReturn();
    }

    @Test
    void getAllProduct_Api_Success() throws Exception {
        //ARRANGE
        Category category = new Category("Category 1", "Description 1");
        Category category1 = new Category("Category 2", "Description 2");

        Product product1 = new Product("Product 1", "Description 1", 10.0, "imageUrl1", category);
        Product product2 = new Product("Product 2", "Description 2", 20.0, "imageUrl2", category1);

        List<Product> products = Arrays.asList(product1, product2);
        when(productService.getAllProducts()).thenReturn(products);

        //expected response
        ProductDTO productDTO1 = product1.toProductDto();
        ProductDTO productDTO2 = product2.toProductDto();
        List<ProductDTO> expectedProductDTOs = Arrays.asList(productDTO1, productDTO2);
        String expectedResponse = objectMapper.writeValueAsString(expectedProductDTOs);
        System.out.println(expectedResponse);

        //ACT and ASSERT
        MvcResult result = mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResponse))
                .andExpect(r -> assertEquals(expectedResponse, r.getResponse().getContentAsString()))
                .andReturn();
    }

    @Test
    void getProductById_Api_Failure() throws Exception {
        // Product with id -1 does not exist
        //ARRANGE
        Long productId = -1L;
        when(productService.getProductById(productId)).thenThrow(new ProductNotExistException("Product not found"));

        //ACT and ASSERT
        MvcResult result = mockMvc.perform(get("/products/{id}", productId))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Something went wrong"))
                .andReturn();
    }


    @Test
    void getAllProduct_Success() throws Exception {
        //AAA
        //ARRANGE
        Category category = new Category("Category 1", "Description 1");
        Category category1 = new Category("Category 2", "Description 2");

        Product product1 = new Product("Product 1", "Description 1", 10.0, "imageUrl1", category);
        Product product2 = new Product("Product 2", "Description 2", 20.0, "imageUrl2", category1);

        List<Product> products = Arrays.asList(product1, product2);
        when(productService.getAllProducts()).thenReturn(products);
        //ACT
        List<ProductDTO> expectedProductDTOs = productController.getAllProducts();

        //ASSERT
        assertEquals(2, expectedProductDTOs.size());
        assertEquals("Product 1", expectedProductDTOs.get(0).getName());
        assertEquals("Product 2", expectedProductDTOs.get(1).getName());
    }

    @Test
    void getProductById_Failure() throws Exception {
        // Product with id -1 does not exist
        //ARRANGE
        Long productId = -1L;
        when(productService.getProductById(productId)).thenThrow(new ProductNotExistException("Product not found"));
        //ASSERT
        Exception exception = assertThrows(ProductNotExistException.class, () -> productController.getProductById(productId));
        assertEquals("Product not found", exception.getMessage());
        verify(productService, times(1)).getProductById(productId);
        // here we are checking that productService.getProductById(productId) is called exactly
        // once during the execution of the test,
        // and it is called with the correct productId.
        // If the method is not called or called with a different productId, the test will fail.
    }

    @Test
    void getProductById_Success() throws Exception {
        //testing with normal method call, not via API invocation
        //ARRANGE
        Long productId = 1L;
        Category category = new Category("Category 1", "Description 1");
        Product product = new Product("Product 1", "Description 1", 10.0, "imageUrl1", category);
        when(productService.getProductById(productId)).thenReturn(product);
        //ACT
        ResponseEntity<ProductDTO> expectedProductDTO = productController.getProductById(productId);
        //ASSERT
        assertEquals("Product 1", expectedProductDTO.getBody().getName());
        assertEquals("Description 1", expectedProductDTO.getBody().getDescription());
        assertEquals(10.0, expectedProductDTO.getBody().getPrice());
    }

}
