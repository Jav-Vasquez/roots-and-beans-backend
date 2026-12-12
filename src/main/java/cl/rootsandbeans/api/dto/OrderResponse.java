package cl.rootsandbeans.api.dto;

import java.time.format.DateTimeFormatter;
import java.util.List;

import cl.rootsandbeans.api.model.Order;
import cl.rootsandbeans.api.model.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private Long id;
    private Long number;
    private String date;
    private CustomerDto customer;
    private List<Item> items;
    private Integer total;
    private String status;
    private Long userId;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Item {
        // id del producto, asi el frontend puede enlazar al detalle
        private Long id;
        private String name;
        private Integer price;
        private String imageUrl;
        private Integer quantity;

        static Item from(OrderItem item) {
            return Item.builder()
                    .id(item.getProductId())
                    .name(item.getName())
                    .price(item.getPrice())
                    .imageUrl(item.getImageUrl())
                    .quantity(item.getQuantity())
                    .build();
        }
    }

    public static OrderResponse from(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .number(order.getNumber())
                .date(order.getDate().format(DATE_FORMAT))
                .customer(CustomerDto.from(order.getCustomer()))
                .items(order.getItems().stream().map(Item::from).toList())
                .total(order.getTotal())
                .status(order.getStatus().getLabel())
                .userId(order.getUser() != null ? order.getUser().getId() : null)
                .build();
    }
}
