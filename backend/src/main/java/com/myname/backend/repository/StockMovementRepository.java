package com.myname.backend.repository;

import com.myname.backend.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    @Query("SELECT m FROM StockMovement m JOIN FETCH m.product LEFT JOIN FETCH m.user "
            + "WHERE m.createdAt >= :since")
    List<StockMovement> findSince(@Param("since") LocalDateTime since);

    @Query("SELECT m FROM StockMovement m JOIN FETCH m.product p LEFT JOIN FETCH m.user "
            + "WHERE m.createdAt >= :since AND p.department.id = :departmentId")
    List<StockMovement> findByDepartmentSince(@Param("since") LocalDateTime since,
                                              @Param("departmentId") Long departmentId);

    @Modifying
    @Query("DELETE FROM StockMovement m WHERE m.product.id = :productId")
    void removeAllForProduct(@Param("productId") Long productId);

    @Modifying
    @Query("UPDATE StockMovement m SET m.user = NULL WHERE m.user.id = :userId")
    void clearUser(@Param("userId") Long userId);
}
