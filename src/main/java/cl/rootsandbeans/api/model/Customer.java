package cl.rootsandbeans.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// datos de despacho que quedan guardados dentro de la orden (columnas de la misma tabla)
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Column(name = "customer_name")
    private String name;

    @Column(name = "customer_last_name")
    private String lastName;

    @Column(name = "customer_email")
    private String email;

    private String street;

    private String apartment;

    private String region;

    private String commune;

    @Column(length = 300)
    private String notes;
}
