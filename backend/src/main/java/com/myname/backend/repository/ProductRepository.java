package com.myname.backend.repository;

import com.myname.backend.model.Product;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku, Long id);
    List<Product> findByDepartmentId(Long departmentId, Sort sort);
    long countByDepartmentId(Long departmentId);
    List<Product> findByManagers_Id(Long userId);

    /** Removes a user from every product's list of responsible staff. */
    @Modifying(flushAutomatically = true)
    @Query(value = "DELETE FROM product_managers WHERE user_id = :userId", nativeQuery = true)
    void removeManager(@Param("userId") Long userId);
}
