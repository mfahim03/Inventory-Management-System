package com.myname.backend.service;

import com.myname.backend.dto.ProductRequest;
import com.myname.backend.dto.ProductResponse;
import com.myname.backend.model.Product;
import com.myname.backend.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.RoundingMode;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list() {
        return productRepository.findAll(Sort.by("name").ascending())
                .stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return ProductResponse.from(find(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {
        String sku = normalizeSku(req.sku());
        if (productRepository.existsBySku(sku)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A product with SKU " + sku + " already exists");
        }
        Product product = new Product();
        apply(product, req, sku);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        Product product = find(id);
        String sku = normalizeSku(req.sku());
        if (productRepository.existsBySkuAndIdNot(sku, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A product with SKU " + sku + " already exists");
        }
        apply(product, req, sku);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(find(id));
    }

    /** Adds (positive) or removes (negative) stock. Quantity can never go below zero. */
    @Transactional
    public ProductResponse adjustStock(Long id, int change) {
        if (change == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Change can't be zero");
        }
        Product product = find(id);
        int newQuantity = product.getQuantity() + change;
        if (newQuantity < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Not enough stock. Current quantity is " + product.getQuantity());
        }
        product.setQuantity(newQuantity);
        return ProductResponse.from(productRepository.save(product));
    }

    private Product find(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private String normalizeSku(String sku) {
        return sku.trim().toUpperCase();
    }

    private void apply(Product product, ProductRequest req, String sku) {
        product.setSku(sku);
        product.setName(req.name().trim());
        product.setDescription(blankToNull(req.description()));
        product.setCategory(blankToNull(req.category()));
        product.setQuantity(req.quantity());
        product.setReorderLevel(req.reorderLevel());
        product.setPrice(req.price().setScale(2, RoundingMode.HALF_UP));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
