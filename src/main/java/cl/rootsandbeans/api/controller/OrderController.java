package cl.rootsandbeans.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.rootsandbeans.api.dto.OrderRequest;
import cl.rootsandbeans.api.dto.OrderResponse;
import cl.rootsandbeans.api.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // todas las ordenes (solo admin)
    @GetMapping
    public List<OrderResponse> findAll() {
        return orderService.findAll();
    }

    // compras del usuario con sesion
    @GetMapping("/mine")
    public List<OrderResponse> findMine() {
        return orderService.findMine();
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable Long id) {
        return orderService.findById(id);
    }

    // checkout
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody OrderRequest data) {
        return orderService.create(data);
    }
}
