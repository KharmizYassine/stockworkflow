package com.stockflow.repository;

import com.stockflow.model.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            select p from Product p
            where (:name is null or lower(p.name) like lower(concat('%', :name, '%')))
              and (:supplierId is null or p.supplier.id = :supplierId)
            """)
    List<Product> search(@Param("name") String name, @Param("supplierId") Long supplierId);

    @Query("select p from Product p where p.quantity <= p.minThreshold")
    List<Product> findLowStock();
}
