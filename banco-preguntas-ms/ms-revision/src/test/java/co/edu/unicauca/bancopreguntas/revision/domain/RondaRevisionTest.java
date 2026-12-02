package co.edu.unicauca.bancopreguntas.revision.domain;

import co.edu.unicauca.bancopreguntas.revision.domain.model.EstadoRevision;
import co.edu.unicauca.bancopreguntas.revision.domain.model.Revision;
import co.edu.unicauca.bancopreguntas.revision.domain.model.RondaRevision;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RondaRevisionTest {

    private Revision revision(String revisor, EstadoRevision estado, LocalDateTime asignada, LocalDateTime evaluada) {
        return new Revision("id-" + revisor, "p1", "A-0001", "¿Pregunta?", 1, revisor, asignada, estado,
                estado == EstadoRevision.ASIGNADA ? null : "obs", evaluada);
    }

    @Test
    @DisplayName("HU-6: la ronda calcula cuantas revisiones van y sus fechas de inicio y cierre")
    void fechasYConteo() {
        LocalDateTime t0 = LocalDateTime.of(2026, 11, 1, 8, 0);
        RondaRevision ronda = new RondaRevision(1, List.of(
                revision("revisor1", EstadoRevision.APROBADA, t0, t0.plusHours(2)),
                revision("revisor2", EstadoRevision.ASIGNADA, t0.plusMinutes(5), null)), null);

        assertEquals(1, ronda.evaluadas());
        assertEquals(t0, ronda.getFechaAsignacion());
        assertEquals(t0.plusHours(2), ronda.getFechaCierre());
        assertEquals(RondaRevision.EN_CURSO, ronda.getResultado());
        assertFalse(ronda.estaTerminada());
    }

    @Test
    @DisplayName("Una ronda sin evaluaciones no tiene fecha de cierre")
    void sinCierre() {
        RondaRevision ronda = new RondaRevision(2, List.of(
                revision("revisor1", EstadoRevision.ASIGNADA, LocalDateTime.now(), null)), "EN_CURSO");
        assertNull(ronda.getFechaCierre());
    }

    @Test
    @DisplayName("La ronda inicia en 1")
    void rondaInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new RondaRevision(0, List.of(), null));
    }
}
