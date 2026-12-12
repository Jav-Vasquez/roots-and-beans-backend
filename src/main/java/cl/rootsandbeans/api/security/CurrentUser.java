package cl.rootsandbeans.api.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import cl.rootsandbeans.api.exception.ApiException;
import cl.rootsandbeans.api.model.Role;
import cl.rootsandbeans.api.model.User;

// entrega el usuario que hizo la peticion (lo dejo ahi el JwtAuthFilter)
@Component
public class CurrentUser {

    public User get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            throw ApiException.unauthorized("Debes iniciar sesión");
        }
        return user;
    }

    public boolean isAdmin() {
        return get().getRole() == Role.ADMIN;
    }
}
