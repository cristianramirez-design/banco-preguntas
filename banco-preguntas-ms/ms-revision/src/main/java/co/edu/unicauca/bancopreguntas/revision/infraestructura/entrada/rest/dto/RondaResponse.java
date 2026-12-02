package co.edu.unicauca.bancopreguntas.revision.infraestructura.entrada.rest.dto;

import co.edu.unicauca.bancopreguntas.revision.domain.model.RondaRevision;

import java.time.LocalDateTime;
import java.util.List;

/** HU-6: una version de la pregunta con sus revisiones y el resultado de esa ronda. */
public record RondaResponse(int version, String resultado, long evaluadas, int totalRevisores,
                            LocalDateTime fechaAsignacion, LocalDateTime fechaCierre,
                            List<RevisionResponse> revisiones) {

    public static RondaResponse de(RondaRevision r) {
        return new RondaResponse(r.getRonda(), r.getResultado(), r.evaluadas(), r.getRevisiones().size(),
                r.getFechaAsignacion(), r.getFechaCierre(),
                r.getRevisiones().stream().map(RevisionResponse::de).toList());
    }
}
