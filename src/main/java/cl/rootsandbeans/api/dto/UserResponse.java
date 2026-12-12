package cl.rootsandbeans.api.dto;

import cl.rootsandbeans.api.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// datos del usuario que se pueden mostrar: nunca se devuelve la contraseña
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String run;
    private String name;
    private String lastName;
    private String email;
    // en minuscula ("admin" o "cliente") como lo usa el frontend
    private String role;
    private String region;
    private String commune;
    private String address;

    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .run(user.getRun())
                .name(user.getName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().name().toLowerCase())
                .region(user.getRegion())
                .commune(user.getCommune())
                .address(user.getAddress())
                .build();
    }
}
