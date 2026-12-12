package cl.rootsandbeans.api.dto;

import cl.rootsandbeans.api.model.Customer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// datos de despacho del checkout
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDto {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String lastName;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    private String email;

    @NotBlank(message = "La calle es obligatoria")
    private String street;

    private String apartment;

    @NotBlank(message = "La región es obligatoria")
    private String region;

    @NotBlank(message = "La comuna es obligatoria")
    private String commune;

    @Size(max = 300, message = "Las indicaciones pueden tener hasta 300 caracteres")
    private String notes;

    public Customer toEntity() {
        return Customer.builder()
                .name(name.trim())
                .lastName(lastName.trim())
                .email(email.trim())
                .street(street.trim())
                .apartment(apartment)
                .region(region)
                .commune(commune)
                .notes(notes)
                .build();
    }

    public static CustomerDto from(Customer customer) {
        return CustomerDto.builder()
                .name(customer.getName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .street(customer.getStreet())
                .apartment(customer.getApartment())
                .region(customer.getRegion())
                .commune(customer.getCommune())
                .notes(customer.getNotes())
                .build();
    }
}
