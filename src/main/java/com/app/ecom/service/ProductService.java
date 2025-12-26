package com.app.ecom.service;

import com.app.ecom.dto.ProductRequest;
import com.app.ecom.dto.ProductResponse;
import com.app.ecom.model.Product;
import com.app.ecom.repository.ProductRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService
{
    private final ProductRepo productRepo;

    public ProductResponse createProduct(ProductRequest productRequest)
    {
        Product product = new Product();
        updateProductFromRequest(product, productRequest);
        Product savedProduct = productRepo.save(product);
        return mapToProductResponse(savedProduct);
    }

    public Optional<ProductResponse> updateProduct(Long id, ProductRequest productRequest)
    {
        return productRepo.findById(id)
                .map(existingProduct -> {
                            updateProductFromRequest(existingProduct, productRequest);
                            Product savedProduct = productRepo.save(existingProduct);
                            return mapToProductResponse(savedProduct);
                        });
    }

    public List<ProductResponse> getAllProducts()
    {
        return productRepo.findByActiveTrue().stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    private void updateProductFromRequest(Product product, ProductRequest productRequest)
    {
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setStock(productRequest.getStock());
        product.setCategory(productRequest.getCategory());
        product.setImageURL(productRequest.getImageURL());
    }

    private ProductResponse mapToProductResponse(Product savedProduct)
    {
        ProductResponse productResponse = new ProductResponse();
        productResponse.setId(savedProduct.getId());
        productResponse.setName(savedProduct.getName());
        productResponse.setDescription(savedProduct.getDescription());
        productResponse.setPrice(savedProduct.getPrice());
        productResponse.setStock(savedProduct.getStock());
        productResponse.setCategory(savedProduct.getCategory());
        productResponse.setImageURL(savedProduct.getImageURL());
        productResponse.setActive(savedProduct.isActive());
        return productResponse;
    }

    public ProductResponse getProduct(Long id)
    {
        return mapToProductResponse(productRepo.findById(id).get());
    }

    public boolean deleteProduct(Long id)
    {
        return productRepo.findById(id)
                .map(existingProduct -> {
                    existingProduct.setActive(false);
                    productRepo.save(existingProduct);
                    return true;
                }).orElse(false);
    }

    public List<ProductResponse> searchProducts(String keyword)
    {
        return productRepo.searchProducts(keyword).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }
}


