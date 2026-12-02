package co.edu.unicauca.bancopreguntas.notificaciones.domain.evento;

import java.time.LocalDateTime;
import java.util.List;

/** Copia local del evento HU-6 que publica ms-revision cuando llega una version mejorada. */
public record NuevaVersionRecibidaEvento(
        String preguntaId,
        String codigo,
        String enunciado,
        String autorLogin,
        int version,
        List<String> revisoresAnteriores,
        String administradorAnterior,
        LocalDateTime fecha) {
}
