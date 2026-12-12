package cl.rootsandbeans.api.dto;

import cl.rootsandbeans.api.model.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// lo que devuelve la API: devolvemos el nombre de la categoria para que React no tenga que buscarlo
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private Integer price;
    private Integer offerPrice;
    private Integer stock;
    private Integer criticalStock;
    private String imageUrl;
    private Long categoryId;
    private String category;

    public static ProductResponse from(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .offerPrice(product.getOfferPrice())
                .stock(product.getStock())
                .criticalStock(product.getCriticalStock())
                .imageUrl(product.getImageUrl())
                .categoryId(product.getCategory().getId())
                .category(product.getCategory().getName())
                .build();
    }
}
