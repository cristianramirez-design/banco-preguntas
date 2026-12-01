package co.edu.unicauca.bancopreguntas.usuarios.domain.excepcion;

/** Ya hay un usuario registrado con ese login (la API responde 409). */
public class UsuarioYaExisteException extends RuntimeException {

    public UsuarioYaExisteException(String login) {
        super("Ya existe el usuario: " + login);
    }
}
