package cl.rootsandbeans.api.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// estado de la orden despues del pago simulado
@Getter
@RequiredArgsConstructor
public enum OrderStatus {
    PAGADA("Pagada"),
    RECHAZADA("Rechazada");

    // texto que se muestra en la tienda
    private final String label;
}
