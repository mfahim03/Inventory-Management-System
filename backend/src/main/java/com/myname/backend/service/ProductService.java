package com.myname.backend.service;

import com.myname.backend.dto.ProductRequest;
import com.myname.backend.dto.ProductResponse;
import com.myname.backend.model.Department;
import com.myname.backend.model.Product;
import com.myname.backend.model.Role;
import com.myname.backend.model.StockMovement;
import com.myname.backend.model.User;
import com.myname.backend.repository.DepartmentRepository;
import com.myname.backend.repository.ProductRepository;
import com.myname.backend.repository.StockMovementRepository;
import com.myname.backend.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final StockMovementRepository movementRepository;

    public ProductService(ProductRepository productRepository,
                          DepartmentRepository departmentRepository,
                          UserRepository userRepository,
                          StockMovementRepository movementRepository) {
        this.productRepository = productRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.movementRepository = movementRepository;
    }

    /**
     * Admins see every product. HODs and staff see only the products of their own department
     * (someone without a department sees none).
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> list(String username) {
        User user = requester(username);
        Sort sort = Sort.by("name").ascending();

        List<Product> products;
        if (user.getRole() == Role.ADMIN) {
            products = productRepository.findAll(sort);
        } else if (user.getDepartment() == null) {
            products = List.of();
        } else {
            products = productRepository.findByDepartmentId(user.getDepartment().getId(), sort);
        }
        return products.stream().map(p -> ProductResponse.from(p, canAdjust(user, p))).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id, String username) {
        User user = requester(username);
        Product product = find(id);
        if (!canView(user, product)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can't view this product");
        }
        return ProductResponse.from(product, canAdjust(user, product));
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {
        String sku = normalizeSku(req.sku());
        if (productRepository.existsBySku(sku)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A product with SKU " + sku + " already exists");
        }
        Product product = new Product();
        apply(product, req, sku);
        product.setDepartment(resolveDepartment(req.departmentId()));
        return ProductResponse.from(productRepository.save(product), true);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        Product product = find(id);
        String sku = normalizeSku(req.sku());
        if (productRepository.existsBySkuAndIdNot(sku, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A product with SKU " + sku + " already exists");
        }
        apply(product, req, sku);

        Department newDepartment = resolveDepartment(req.departmentId());
        Long oldId = product.getDepartment() == null ? null : product.getDepartment().getId();
        Long newId = newDepartment == null ? null : newDepartment.getId();
        if (!Objects.equals(oldId, newId)) {
            // The responsible staff belonged to the old department.
            product.getManagers().clear();
        }
        product.setDepartment(newDepartment);
        return ProductResponse.from(productRepository.save(product), true);
    }

    @Transactional
    public void delete(Long id) {
        Product product = find(id);
        movementRepository.removeAllForProduct(id);
        productRepository.delete(product);
    }

    /**
     * Adds (positive) or removes (negative) stock and records it for the reports.
     * Admins can adjust anything, an HOD any product in their department, and staff only the
     * products they have been made responsible for.
     */
    @Transactional
    public ProductResponse adjustStock(Long id, int change, String username) {
        if (change == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Change can't be zero");
        }
        User user = requester(username);
        Product product = find(id);

        if (!canAdjust(user, product)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You are not responsible for managing this product's stock");
        }

        int newQuantity = product.getQuantity() + change;
        if (newQuantity < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Not enough stock. Current quantity is " + product.getQuantity());
        }
        product.setQuantity(newQuantity);
        Product saved = productRepository.save(product);
        movementRepository.save(new StockMovement(saved, user, change));
        return ProductResponse.from(saved, true);
    }

    // ---- permission rules ----

    private boolean sameDepartment(User user, Product product) {
        return user.getDepartment() != null
                && product.getDepartment() != null
                && user.getDepartment().getId().equals(product.getDepartment().getId());
    }

    private boolean canView(User user, Product product) {
        return user.getRole() == Role.ADMIN || sameDepartment(user, product);
    }

    private boolean canAdjust(User user, Product product) {
        return switch (user.getRole()) {
            case ADMIN -> true;
            case HOD -> sameDepartment(user, product);
            case STAFF -> sameDepartment(user, product)
                    && product.getManagers().stream().anyMatch(m -> m.getId().equals(user.getId()));
        };
    }

    // ---- helpers ----

    private User requester(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private Product find(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private Department resolveDepartment(Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department not found"));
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
