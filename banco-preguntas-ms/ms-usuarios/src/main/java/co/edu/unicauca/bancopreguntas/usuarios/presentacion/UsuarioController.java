package co.edu.unicauca.bancopreguntas.usuarios.presentacion;

import co.edu.unicauca.bancopreguntas.usuarios.domain.model.Rol;
import co.edu.unicauca.bancopreguntas.usuarios.domain.model.Usuario;
import co.edu.unicauca.bancopreguntas.usuarios.domain.servicio.UsuarioService;
import co.edu.unicauca.bancopreguntas.usuarios.presentacion.dto.LoginRequest;
import co.edu.unicauca.bancopreguntas.usuarios.presentacion.dto.UsuarioRequest;
import co.edu.unicauca.bancopreguntas.usuarios.presentacion.dto.UsuarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * Directorio de perfiles (nombre, correo y roles). La autenticacion la hace Keycloak: el API Gateway
 * valida el token JWT y envia el usuario autenticado en el encabezado X-Usuario.
 */
@RestController
@Tag(name = "Usuarios")
public class UsuarioController {

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/api/usuarios")
    @Operation(summary = "Listar usuarios, opcionalmente por rol (AUTOR, REVISOR, ADMINISTRADOR)")
    public List<UsuarioResponse> listar(@RequestParam(required = false) Rol rol) {
        return servicio.listar(rol).stream().map(UsuarioResponse::de).toList();
    }

    @GetMapping("/api/usuarios/{login}")
    @Operation(summary = "Consultar un usuario (lo usan ms-revision y ms-notificaciones)")
    public UsuarioResponse obtener(@PathVariable String login) {
        return UsuarioResponse.de(servicio.obtener(login));
    }

    @PostMapping("/api/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar el perfil de un usuario creado en Keycloak (rol ADMINISTRADOR, por Postman)")
    public UsuarioResponse registrar(@RequestBody UsuarioRequest req) {
        Set<Rol> roles = req.roles() == null ? Set.of() : req.roles();
        return UsuarioResponse.de(servicio.registrar(new Usuario(req.login(), req.nombre(), req.email(), roles)));
    }

    @GetMapping("/api/auth/perfil")
    @Operation(summary = "Perfil del usuario autenticado (el login viene del token JWT)")
    public UsuarioResponse perfil(@RequestHeader("X-Usuario") String usuario) {
        return UsuarioResponse.de(servicio.iniciarSesion(usuario));
    }

    @PostMapping("/api/auth/login")
    @Operation(summary = "Compatibilidad con el segundo corte: perfil a partir de un login")
    public UsuarioResponse iniciarSesion(@RequestBody LoginRequest request) {
        return UsuarioResponse.de(servicio.iniciarSesion(request.login()));
    }
}
