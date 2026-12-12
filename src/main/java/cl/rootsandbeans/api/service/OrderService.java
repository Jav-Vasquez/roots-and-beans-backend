package cl.rootsandbeans.api.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.rootsandbeans.api.dto.OrderRequest;
import cl.rootsandbeans.api.dto.OrderResponse;
import cl.rootsandbeans.api.exception.ApiException;
import cl.rootsandbeans.api.model.Order;
import cl.rootsandbeans.api.model.OrderItem;
import cl.rootsandbeans.api.model.OrderStatus;
import cl.rootsandbeans.api.model.Product;
import cl.rootsandbeans.api.model.User;
import cl.rootsandbeans.api.repository.OrderRepository;
import cl.rootsandbeans.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    // si la compra supera este monto el banco simulado rechaza el pago
    public static final int PAYMENT_LIMIT = 100000;

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orderRepository.findAllByOrderByIdDesc().stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findMine() {
        return orderRepository.findByUserIdOrderByIdDesc(currentUser.get().getId()).stream()
                .map(OrderResponse::from).toList();
    }

    // un cliente solo puede ver sus propias ordenes; el admin puede ver todas
    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("No existe la orden " + id));
        User user = currentUser.get();
        boolean isOwner = order.getUser() != null && order.getUser().getId().equals(user.getId());
        if (!isOwner && !currentUser.isAdmin()) {
            throw ApiException.forbidden("No puedes ver una orden de otro cliente");
        }
        return OrderResponse.from(order);
    }

    // checkout: calcula el total con los precios de la base de datos, simula el pago y descuenta stock
    @Transactional
    public OrderResponse create(OrderRequest data) {
        Order order = Order.builder()
                .date(LocalDate.now())
                .customer(data.getCustomer().toEntity())
                .user(currentUser.get())
                .total(0)
                .status(OrderStatus.PAGADA)
                .build();

        int total = 0;
        for (OrderRequest.Item requested : data.getItems()) {
            Product product = productService.getEntity(requested.getProductId());
            if (requested.getQuantity() > product.getStock()) {
                throw ApiException.badRequest("No hay stock suficiente de " + product.getName()
                        + " (quedan " + product.getStock() + ")");
            }
            int price = product.getFinalPrice();
            total += price * requested.getQuantity();
            order.addItem(OrderItem.builder()
                    .productId(product.getId())
                    .name(product.getName())
                    .price(price)
                    .imageUrl(product.getImageUrl())
                    .quantity(requested.getQuantity())
                    .build());
        }
        order.setTotal(total);

        if (total > PAYMENT_LIMIT) {
            // pago rechazado: la orden queda guardada pero no se toca el stock
            order.setStatus(OrderStatus.RECHAZADA);
        } else {
            // pago aprobado: se descuenta el stock (la transaccion guarda los cambios de cada producto)
            for (OrderItem item : order.getItems()) {
                Product product = productService.getEntity(item.getProductId());
                product.setStock(product.getStock() - item.getQuantity());
            }
        }
        return OrderResponse.from(orderRepository.save(order));
    }
}
