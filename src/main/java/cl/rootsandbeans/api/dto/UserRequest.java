package cl.rootsandbeans.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

// datos de un usuario creado o editado desde el panel de administrador
// (en el registro de la tienda se usa RegisterRequest)
@Data
public class UserRequest {

    @NotBlank(message = "El RUN es obligatorio")
    private String run;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre puede tener hasta 50 caracteres")
    private String name;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 80, message = "Los apellidos pueden tener hasta 80 caracteres")
    private String lastName;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Pattern(regexp = "(?i)^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$",
            message = "Usa un correo @duoc.cl, @profesor.duoc.cl o @gmail.com")
    private String email;

    // al editar puede venir vacia: en ese caso se mantiene la clave anterior
    private String password;

    @NotBlank(message = "El rol es obligatorio")
    @Pattern(regexp = "(?i)admin|cliente", message = "El rol debe ser admin o cliente")
    private String role;

    private String region;

    private String commune;

    private String address;
}
