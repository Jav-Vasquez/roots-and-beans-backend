package cl.rootsandbeans.api.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.rootsandbeans.api.dto.OrderResponse;
import cl.rootsandbeans.api.dto.UserRequest;
import cl.rootsandbeans.api.dto.UserResponse;
import cl.rootsandbeans.api.exception.ApiException;
import cl.rootsandbeans.api.model.Role;
import cl.rootsandbeans.api.model.User;
import cl.rootsandbeans.api.repository.OrderRepository;
import cl.rootsandbeans.api.repository.UserRepository;
import cl.rootsandbeans.api.security.CurrentUser;
import cl.rootsandbeans.api.util.RunValidator;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return UserResponse.from(getEntity(id));
    }

    // historial de compras que se muestra en la vista del usuario
    @Transactional(readOnly = true)
    public List<OrderResponse> findOrders(Long id) {
        getEntity(id);
        return orderRepository.findByUserIdOrderByIdDesc(id).stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public UserResponse create(UserRequest data) {
        if (data.getPassword() == null || data.getPassword().length() < 6 || data.getPassword().length() > 20) {
            throw ApiException.badRequest("La contraseña debe tener entre 6 y 20 caracteres");
        }
        String run = checkRun(data.getRun(), null);
        String email = checkEmail(data.getEmail(), null);

        User user = User.builder()
                .run(run)
                .name(data.getName().trim())
                .lastName(data.getLastName().trim())
                .email(email)
                .password(passwordEncoder.encode(data.getPassword()))
                .role(Role.valueOf(data.getRole().toUpperCase()))
                .region(data.getRegion())
                .commune(data.getCommune())
                .address(data.getAddress())
                .build();
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UserRequest data) {
        User user = getEntity(id);
        Role newRole = Role.valueOf(data.getRole().toUpperCase());

        // el admin no se puede quitar su propio rol, si no nadie podria entrar al panel
        if (user.getId().equals(currentUser.get().getId()) && newRole != Role.ADMIN) {
            throw ApiException.badRequest("No puedes quitarte el rol de administrador");
        }

        user.setRun(checkRun(data.getRun(), id));
        user.setEmail(checkEmail(data.getEmail(), id));
        user.setName(data.getName().trim());
        user.setLastName(data.getLastName().trim());
        user.setRole(newRole);
        user.setRegion(data.getRegion());
        user.setCommune(data.getCommune());
        user.setAddress(data.getAddress());

        // la clave solo se cambia si viene una nueva
        if (data.getPassword() != null && !data.getPassword().isBlank()) {
            if (data.getPassword().length() < 6 || data.getPassword().length() > 20) {
                throw ApiException.badRequest("La contraseña debe tener entre 6 y 20 caracteres");
            }
            user.setPassword(passwordEncoder.encode(data.getPassword()));
        }
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        User user = getEntity(id);
        if (user.getId().equals(currentUser.get().getId())) {
            throw ApiException.badRequest("No puedes eliminar tu propia cuenta");
        }
        // las ordenes se mantienen (tienen los datos del cliente), solo se desligan del usuario
        orderRepository.findByUserIdOrderByIdDesc(id).forEach(order -> order.setUser(null));
        userRepository.delete(user);
    }

    // valida el RUN con el digito verificador y que no este repetido
    String checkRun(String run, Long id) {
        if (!RunValidator.isValid(run)) {
            throw ApiException.badRequest("El RUN no es válido");
        }
        String normalized = RunValidator.normalize(run);
        boolean taken = id == null ? userRepository.existsByRun(normalized) : userRepository.existsByRunAndIdNot(normalized, id);
        if (taken) {
            throw ApiException.conflict("Ese RUN ya está registrado");
        }
        return normalized;
    }

    String checkEmail(String email, Long id) {
        String clean = email.trim().toLowerCase();
        boolean taken = id == null ? userRepository.existsByEmailIgnoreCase(clean)
                : userRepository.existsByEmailIgnoreCaseAndIdNot(clean, id);
        if (taken) {
            throw ApiException.conflict("Ese correo ya está registrado");
        }
        return clean;
    }

    User getEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("No existe el usuario " + id));
    }
}
