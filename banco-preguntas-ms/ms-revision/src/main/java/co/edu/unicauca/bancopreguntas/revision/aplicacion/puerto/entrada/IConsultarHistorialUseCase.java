package co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.entrada;

import co.edu.unicauca.bancopreguntas.revision.domain.model.RondaRevision;

import java.util.List;

/** Puerto de entrada de la HU-6: historial de revisiones de una pregunta, agrupado por version. */
public interface IConsultarHistorialUseCase {

    List<RondaRevision> historial(String preguntaId);
}
