package co.edu.unicauca.bancopreguntas.usuarios.presentacion.dto;

import co.edu.unicauca.bancopreguntas.usuarios.domain.model.Rol;

import java.util.Set;

/**
 * Datos para registrar el perfil de un usuario. El login debe ser el mismo username creado en
 * Keycloak (Keycloak guarda la contrasena y los roles del token; ms-usuarios guarda nombre y correo).
 */
public record UsuarioRequest(String login, String nombre, String email, Set<Rol> roles) {
}
