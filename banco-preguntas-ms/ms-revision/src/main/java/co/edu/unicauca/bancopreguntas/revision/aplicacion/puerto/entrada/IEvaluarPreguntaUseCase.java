package co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.entrada;

import co.edu.unicauca.bancopreguntas.revision.domain.model.Decision;
import co.edu.unicauca.bancopreguntas.revision.domain.model.Revision;

import java.util.List;

/** Puerto de entrada de la HU-5: el revisor lista lo que le asignaron y aprueba o rechaza. */
public interface IEvaluarPreguntaUseCase {

    List<Revision> listarAsignadas(String revisorLogin);

    Revision evaluar(String revisionId, String revisorLogin, Decision decision, String observaciones);

    List<Revision> observacionesDePregunta(String preguntaId);
}
