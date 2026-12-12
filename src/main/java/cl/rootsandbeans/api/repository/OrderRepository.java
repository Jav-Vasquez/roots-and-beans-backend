package cl.rootsandbeans.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.rootsandbeans.api.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByOrderByIdDesc();

    // historial de compras de un usuario
    List<Order> findByUserIdOrderByIdDesc(Long userId);
}
