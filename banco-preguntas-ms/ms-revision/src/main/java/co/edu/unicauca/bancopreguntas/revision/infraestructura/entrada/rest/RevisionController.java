package co.edu.unicauca.bancopreguntas.revision.infraestructura.entrada.rest;

import co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.entrada.IAsignarRevisoresUseCase;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.entrada.IConsultarHistorialUseCase;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.entrada.IEvaluarPreguntaUseCase;
import co.edu.unicauca.bancopreguntas.revision.infraestructura.entrada.rest.dto.AsignacionRequest;
import co.edu.unicauca.bancopreguntas.revision.infraestructura.entrada.rest.dto.EvaluacionRequest;
import co.edu.unicauca.bancopreguntas.revision.infraestructura.entrada.rest.dto.PendienteResponse;
import co.edu.unicauca.bancopreguntas.revision.infraestructura.entrada.rest.dto.RevisionResponse;
import co.edu.unicauca.bancopreguntas.revision.infraestructura.entrada.rest.dto.RondaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Adaptador de entrada REST (arquitectura hexagonal). Solo conoce los puertos de entrada (casos de
 * uso), no las clases concretas. El usuario llega en el encabezado X-Usuario, que el API Gateway
 * pone a partir del token JWT validado contra Keycloak (el cliente no puede falsificarlo).
 */
@RestController
@RequestMapping("/api/revisiones")
@Tag(name = "Revisiones", description = "HU-4 asignar revisores, HU-5 evaluar y HU-6 historial de revisiones")
public class RevisionController {

    private final IAsignarRevisoresUseCase asignacion;
    private final IEvaluarPreguntaUseCase evaluacion;
    private final IConsultarHistorialUseCase historial;

    public RevisionController(IAsignarRevisoresUseCase asignacion, IEvaluarPreguntaUseCase evaluacion,
                              IConsultarHistorialUseCase historial) {
        this.asignacion = asignacion;
        this.evaluacion = evaluacion;
        this.historial = historial;
    }

    @GetMapping("/pendientes")
    @Operation(summary = "HU-4: preguntas enviadas a revision que aun no tienen revisores (rol ADMINISTRADOR)")
    public List<PendienteResponse> pendientes() {
        return asignacion.listarPendientes().stream().map(PendienteResponse::de).toList();
    }

    @PostMapping("/asignaciones")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "HU-4: asignar de 1 a 3 revisores a una pregunta (publica RevisoresAsignados)")
    public List<RevisionResponse> asignar(@Valid @RequestBody AsignacionRequest req,
                                          @RequestHeader(value = "X-Usuario", required = false) String usuario) {
        List<String> revisores = req.revisores() == null ? List.of() : req.revisores();
        // El administrador es quien viene en el token; el campo del cuerpo solo se usa si no hay token
        String administrador = usuario != null && !usuario.isBlank() ? usuario.trim().toLowerCase() : req.administrador();
        return asignacion.asignar(req.preguntaId(), revisores, administrador).stream()
                .map(RevisionResponse::de).toList();
    }

    @GetMapping("/mias")
    @Operation(summary = "HU-5: revisiones asignadas al revisor autenticado")
    public List<RevisionResponse> mias(@RequestHeader("X-Usuario") String revisor) {
        return evaluacion.listarAsignadas(revisor.trim().toLowerCase()).stream().map(RevisionResponse::de).toList();
    }

    @PostMapping("/{id}/evaluacion")
    @Operation(summary = "HU-5: aprobar o rechazar (rechazar exige observaciones)")
    public RevisionResponse evaluar(@PathVariable String id, @RequestHeader("X-Usuario") String revisor,
                                    @Valid @RequestBody EvaluacionRequest req) {
        return RevisionResponse.de(evaluacion.evaluar(id, revisor.trim().toLowerCase(), req.decision(),
                req.observaciones()));
    }

    @GetMapping("/pregunta/{preguntaId}")
    @Operation(summary = "HU-5: observaciones de los revisores sobre una pregunta (las ve el autor)")
    public List<RevisionResponse> dePregunta(@PathVariable String preguntaId) {
        return evaluacion.observacionesDePregunta(preguntaId).stream().map(RevisionResponse::de).toList();
    }

    @GetMapping("/pregunta/{preguntaId}/historial")
    @Operation(summary = "HU-6: historial de revisiones por version (ronda), con su resultado y observaciones")
    public List<RondaResponse> historial(@PathVariable String preguntaId) {
        return historial.historial(preguntaId).stream().map(RondaResponse::de).toList();
    }
}
