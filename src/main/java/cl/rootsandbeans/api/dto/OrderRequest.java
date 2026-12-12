package cl.rootsandbeans.api.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// lo que manda el checkout: datos de despacho y los productos del carrito.
// el precio y el total NO vienen del navegador, los calcula el backend con los precios de la base de datos
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

    @NotNull(message = "Faltan los datos de despacho")
    @Valid
    private CustomerDto customer;

    @NotEmpty(message = "El carrito está vacío")
    @Valid
    private List<Item> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {

        @NotNull(message = "Falta el producto")
        private Long productId;

        @NotNull(message = "Falta la cantidad")
        @Min(value = 1, message = "La cantidad mínima es 1")
        private Integer quantity;
    }
}
