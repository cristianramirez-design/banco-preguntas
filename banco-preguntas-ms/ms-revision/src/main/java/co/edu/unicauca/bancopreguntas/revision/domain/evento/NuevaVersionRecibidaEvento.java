package co.edu.unicauca.bancopreguntas.revision.domain.evento;

import java.time.LocalDateTime;
import java.util.List;

/**
 * HU-6: el autor corrigio una pregunta rechazada y envio una version mejorada. ms-revision lo
 * publica para que ms-notificaciones avise a los implicados de la ronda anterior (administrador
 * y revisores) y al propio autor.
 */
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
