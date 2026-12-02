package co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.salida;

import co.edu.unicauca.bancopreguntas.revision.domain.evento.NuevaVersionRecibidaEvento;
import co.edu.unicauca.bancopreguntas.revision.domain.evento.PreguntaEvaluadaEvento;
import co.edu.unicauca.bancopreguntas.revision.domain.evento.RevisoresAsignadosEvento;

/** Puerto de salida hacia el bus de eventos (RabbitMQ). */
public interface IPublicadorEventos {

    void revisoresAsignados(RevisoresAsignadosEvento evento);

    void preguntaEvaluada(PreguntaEvaluadaEvento evento);

    /** HU-6: llego una version mejorada de una pregunta que ya habia sido revisada. */
    void nuevaVersionRecibida(NuevaVersionRecibidaEvento evento);
}
