package co.edu.unicauca.bancopreguntas.revision.domain.model;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Objeto de valor (DDD) de la HU-6: una ronda de revision corresponde a una version de la pregunta.
 * Agrupa las revisiones de esa version y el resultado que decidio la politica (o EN_CURSO).
 */
public final class RondaRevision {

    public static final String EN_CURSO = "EN_CURSO";

    private final int ronda;
    private final List<Revision> revisiones;
    private final String resultado;

    public RondaRevision(int ronda, List<Revision> revisiones, String resultado) {
        if (ronda < 1) {
            throw new IllegalArgumentException("La ronda inicia en 1.");
        }
        this.ronda = ronda;
        this.revisiones = List.copyOf(Objects.requireNonNull(revisiones));
        this.resultado = resultado == null ? EN_CURSO : resultado;
    }

    public int getRonda() {
        return ronda;
    }

    public List<Revision> getRevisiones() {
        return revisiones;
    }

    public String getResultado() {
        return resultado;
    }

    public boolean estaTerminada() {
        return !EN_CURSO.equals(resultado);
    }

    /** Cuantos revisores ya dejaron su evaluacion en esta ronda. */
    public long evaluadas() {
        return revisiones.stream().filter(Revision::estaEvaluada).count();
    }

    /** Fecha en que se asignaron los revisores de la ronda. */
    public LocalDateTime getFechaAsignacion() {
        return revisiones.stream().map(Revision::getFechaAsignacion).filter(Objects::nonNull)
                .min(Comparator.naturalOrder()).orElse(null);
    }

    /** Fecha de la ultima evaluacion de la ronda. */
    public LocalDateTime getFechaCierre() {
        return revisiones.stream().map(Revision::getFechaEvaluacion).filter(Objects::nonNull)
                .max(Comparator.naturalOrder()).orElse(null);
    }
}
