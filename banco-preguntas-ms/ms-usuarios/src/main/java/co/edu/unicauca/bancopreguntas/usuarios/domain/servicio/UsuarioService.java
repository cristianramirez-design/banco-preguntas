package co.edu.unicauca.bancopreguntas.usuarios.domain.servicio;

import co.edu.unicauca.bancopreguntas.usuarios.domain.excepcion.UsuarioNoEncontradoException;
import co.edu.unicauca.bancopreguntas.usuarios.domain.excepcion.UsuarioYaExisteException;
import co.edu.unicauca.bancopreguntas.usuarios.domain.model.Rol;
import co.edu.unicauca.bancopreguntas.usuarios.domain.model.Usuario;
import co.edu.unicauca.bancopreguntas.usuarios.domain.repositorio.IUsuarioRepositorio;

import java.util.Comparator;
import java.util.List;

/** Casos de uso de la Gestion de Usuarios. */
public class UsuarioService {

    private final IUsuarioRepositorio repositorio;

    public UsuarioService(IUsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /** Lista los usuarios; si se indica un rol, solo los que lo tienen (p. ej. REVISOR para la HU-4). */
    public List<Usuario> listar(Rol rol) {
        return repositorio.listarTodos().stream()
                .filter(u -> rol == null || u.tieneRol(rol))
                .sorted(Comparator.comparing(Usuario::getLogin))
                .toList();
    }

    public Usuario obtener(String login) {
        if (login == null) {
            throw new UsuarioNoEncontradoException("(vacio)");
        }
        return repositorio.buscarPorLogin(login.trim().toLowerCase())
                .orElseThrow(() -> new UsuarioNoEncontradoException(login));
    }

    /**
     * Perfil del usuario que ya se autentico. La autenticacion (contrasena) la hace Keycloak y el
     * API Gateway valida el token JWT; aqui solo se devuelven nombre, correo y roles del perfil.
     */
    public Usuario iniciarSesion(String login) {
        return obtener(login);
    }

    /** Registra el perfil de un usuario creado en Keycloak (lo usa el administrador por Postman). */
    public Usuario registrar(Usuario usuario) {
        if (usuario.getEmail() == null || usuario.getEmail().isBlank() || !usuario.getEmail().contains("@")) {
            throw new IllegalArgumentException("El correo del usuario no es valido.");
        }
        if (repositorio.buscarPorLogin(usuario.getLogin()).isPresent()) {
            throw new UsuarioYaExisteException(usuario.getLogin());
        }
        return repositorio.guardar(usuario);
    }

    /** Registra los usuarios de prueba si la base esta vacia. */
    public void cargarIniciales(List<Usuario> usuarios) {
        if (repositorio.contar() == 0) {
            usuarios.forEach(repositorio::guardar);
        }
    }
}
