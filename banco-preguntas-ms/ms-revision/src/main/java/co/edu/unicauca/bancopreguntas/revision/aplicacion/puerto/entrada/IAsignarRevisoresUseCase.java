package co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.entrada;

import co.edu.unicauca.bancopreguntas.revision.domain.model.PreguntaPendiente;
import co.edu.unicauca.bancopreguntas.revision.domain.model.Revision;

import java.util.List;

/** Puerto de entrada de la HU-4: bandeja del administrador y asignacion de 1 a 3 revisores. */
public interface IAsignarRevisoresUseCase {

    List<PreguntaPendiente> listarPendientes();

    List<Revision> asignar(String preguntaId, List<String> loginsRevisores, String administradorLogin);
}
