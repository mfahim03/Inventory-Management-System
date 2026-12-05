package com.myname.backend.controller;

import com.myname.backend.dto.ProductRequest;
import com.myname.backend.dto.ProductResponse;
import com.myname.backend.dto.StockAdjustRequest;
import com.myname.backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * URL-level rules are in SecurityConfig; finer rules (which products you may see or adjust)
 * are in ProductService:
 *   GET                  -> ADMIN (all), HOD and STAFF (own department only)
 *   PATCH .../stock      -> ADMIN, HOD (own department), STAFF (only products assigned to them)
 *   POST, PUT, DELETE    -> ADMIN only
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> list(Authentication authentication) {
        return productService.list(authentication.getName());
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id, Authentication authentication) {
        return productService.get(id, authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest req) {
        return productService.create(req);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest req) {
        return productService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }

    @PatchMapping("/{id}/stock")
    public ProductResponse adjustStock(@PathVariable Long id,
                                       @Valid @RequestBody StockAdjustRequest req,
                                       Authentication authentication) {
        return productService.adjustStock(id, req.change(), authentication.getName());
    }
}
