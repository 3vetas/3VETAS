package com.api.tresvetas.security.model;

import com.api.tresvetas.usuarios.entity.Usuario;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Describe el componente UserDetailsImpl del dominio security y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public final class UserDetailsImpl implements UserDetails {

    private final Integer id;
    private final String email;
    private final String password;
    private final int versionCredenciales;
    private final boolean activo;
    private final Collection<? extends GrantedAuthority> authorities;

    private UserDetailsImpl(
            Integer id,
            String email,
            String password,
            int versionCredenciales,
            boolean activo,
            Collection<? extends GrantedAuthority> authorities
    ) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.versionCredenciales = versionCredenciales;
        this.activo = activo;
        this.authorities = authorities;
    }

    /**
     * Ejecuta la operación from definida por este componente.
     * @param usuario parámetro de la operación
     * @return resultado de la operación
     */
    public static UserDetailsImpl from(Usuario usuario) {
        String nombreRol = usuario.getRol().getNombre();

        return new UserDetailsImpl(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getPasswordHash(),
                usuario.getVersionCredenciales(),
                Boolean.TRUE.equals(usuario.getActivo()),
                List.of(new SimpleGrantedAuthority("ROLE_" + nombreRol))
        );
    }

    /**
     * Ejecuta la operación getId definida por este componente.
     * @return resultado de la operación
     */
    public Integer getId() {
        return id;
    }

    /**
     * Ejecuta la operación getVersionCredenciales definida por este componente.
     * @return resultado de la operación
     */
    public int getVersionCredenciales() {
        return versionCredenciales;
    }

    @Override
    /**
     * Ejecuta la operación getAuthorities definida por este componente.
     * @return resultado de la operación
     */
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    /**
     * Ejecuta la operación getPassword definida por este componente.
     * @return resultado de la operación
     */
    public String getPassword() {
        return password;
    }

    @Override
    /**
     * Ejecuta la operación getUsername definida por este componente.
     * @return resultado de la operación
     */
    public String getUsername() {
        return email;
    }

    @Override
    /**
     * Ejecuta la operación isAccountNonExpired definida por este componente.
     * @return resultado de la operación
     */
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    /**
     * Ejecuta la operación isAccountNonLocked definida por este componente.
     * @return resultado de la operación
     */
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    /**
     * Ejecuta la operación isCredentialsNonExpired definida por este componente.
     * @return resultado de la operación
     */
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    /**
     * Ejecuta la operación isEnabled definida por este componente.
     * @return resultado de la operación
     */
    public boolean isEnabled() {
        return activo;
    }
}