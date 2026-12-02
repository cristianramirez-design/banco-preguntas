package co.edu.unicauca.bancopreguntas.revision.aplicacion.servicio;

import co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.entrada.IConsultarHistorialUseCase;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.salida.IRevisionRepositorio;
import co.edu.unicauca.bancopreguntas.revision.domain.model.Revision;
import co.edu.unicauca.bancopreguntas.revision.domain.model.RondaRevision;
import co.edu.unicauca.bancopreguntas.revision.domain.politica.IPoliticaDecision;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * HU-6: el autor consulta el historial de revisiones de su pregunta. Cada ronda es una version;
 * el resultado de cada ronda lo vuelve a calcular la misma politica (Strategy) que decidio.
 */
public class HistorialService implements IConsultarHistorialUseCase {

    private final IRevisionRepositorio revisiones;
    private final IPoliticaDecision politica;

    public HistorialService(IRevisionRepositorio revisiones, IPoliticaDecision politica) {
        this.revisiones = revisiones;
        this.politica = politica;
    }

    @Override
    public List<RondaRevision> historial(String preguntaId) {
        Map<Integer, List<Revision>> porRonda = new TreeMap<>(Comparator.reverseOrder());
        for (Revision r : revisiones.listarPorPregunta(preguntaId)) {
            porRonda.computeIfAbsent(r.getRonda(), k -> new ArrayList<>()).add(r);
        }
        List<RondaRevision> resultado = new ArrayList<>();
        porRonda.forEach((ronda, lista) -> {
            lista.sort(Comparator.comparing(Revision::getRevisorLogin));
            String decision = politica.decidir(lista).map(Enum::name).orElse(RondaRevision.EN_CURSO);
            resultado.add(new RondaRevision(ronda, lista, decision));
        });
        return resultado; // la version mas reciente primero
    }
}
