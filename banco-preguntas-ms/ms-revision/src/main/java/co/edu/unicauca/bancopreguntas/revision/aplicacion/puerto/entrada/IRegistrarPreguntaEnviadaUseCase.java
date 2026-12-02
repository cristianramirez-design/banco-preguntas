package co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.entrada;

import co.edu.unicauca.bancopreguntas.revision.domain.evento.PreguntaEnviadaARevisionEvento;
import co.edu.unicauca.bancopreguntas.revision.domain.model.PreguntaPendiente;

/**
 * Puerto de entrada (arquitectura hexagonal): caso de uso que se dispara cuando ms-preguntas
 * publica que una pregunta fue enviada a revision. Lo invoca el adaptador de mensajeria.
 */
public interface IRegistrarPreguntaEnviadaUseCase {

    PreguntaPendiente registrarPendiente(PreguntaEnviadaARevisionEvento evento);
}
