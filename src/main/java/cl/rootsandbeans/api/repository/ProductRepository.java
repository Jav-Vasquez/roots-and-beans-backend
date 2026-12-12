package cl.rootsandbeans.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import cl.rootsandbeans.api.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOrderByIdAsc();

    List<Product> findByCategoryIdOrderByIdAsc(Long categoryId);

    long countByCategoryId(Long categoryId);

    // productos con stock igual o menor al stock critico
    @Query("select p from Product p where p.stock <= p.criticalStock order by p.stock asc")
    List<Product> findCritical();
}
