package co.edu.unicauca.bancopreguntas.revision.domain;

import co.edu.unicauca.bancopreguntas.revision.aplicacion.servicio.AsignacionService;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.servicio.EvaluacionService;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.servicio.HistorialService;
import co.edu.unicauca.bancopreguntas.revision.domain.model.Decision;
import co.edu.unicauca.bancopreguntas.revision.domain.model.Revision;
import co.edu.unicauca.bancopreguntas.revision.domain.model.RondaRevision;
import co.edu.unicauca.bancopreguntas.revision.domain.politica.PoliticaUnanimidad;
import co.edu.unicauca.bancopreguntas.revision.util.Dobles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** HU-6: historial de revisiones por version y aviso de version mejorada. */
class HistorialServiceTest {

    private Dobles.PublicadorEspia publicador;
    private AsignacionService asignacion;
    private EvaluacionService evaluacion;
    private HistorialService historial;

    @BeforeEach
    void inicializar() {
        Dobles.PendientesMemoria pendientes = new Dobles.PendientesMemoria();
        Dobles.RevisionesMemoria repo = new Dobles.RevisionesMemoria();
        publicador = new Dobles.PublicadorEspia();
        PoliticaUnanimidad politica = new PoliticaUnanimidad();
        asignacion = new AsignacionService(pendientes, repo, new Dobles.DirectorioFijo(), publicador);
        evaluacion = new EvaluacionService(repo, pendientes, politica, publicador);
        historial = new HistorialService(repo, politica);
    }

    private void rondaRechazada() {
        asignacion.registrarPendiente(Dobles.eventoEnvio("p1", "autor1"));
        List<Revision> r = asignacion.asignar("p1", List.of("revisor1", "revisor2"), "admin");
        evaluacion.evaluar(r.get(0).getId(), "revisor1", Decision.APROBAR, "Bien");
        evaluacion.evaluar(r.get(1).getId(), "revisor2", Decision.RECHAZAR, "La opcion D esta muy cerca");
    }

    @Test
    @DisplayName("HU-6: sin revisores asignados el historial esta vacio")
    void historialVacio() {
        asignacion.registrarPendiente(Dobles.eventoEnvio("p1", "autor1"));
        assertTrue(historial.historial("p1").isEmpty());
    }

    @Test
    @DisplayName("HU-6: la primera ronda rechazada aparece con sus observaciones")
    void primeraRondaRechazada() {
        rondaRechazada();
        List<RondaRevision> rondas = historial.historial("p1");

        assertEquals(1, rondas.size());
        assertEquals(1, rondas.get(0).getRonda());
        assertEquals("RECHAZADA", rondas.get(0).getResultado());
        assertEquals(2, rondas.get(0).evaluadas());
        assertTrue(rondas.get(0).estaTerminada());
    }

    @Test
    @DisplayName("HU-6: al reenviar la version mejorada se publica NuevaVersionRecibida a los implicados")
    void versionMejoradaNotifica() {
        rondaRechazada();
        asignacion.registrarPendiente(Dobles.eventoEnvio("p1", "autor1"));

        assertEquals(1, publicador.nuevasVersiones.size());
        assertEquals(2, publicador.nuevasVersiones.get(0).version());
        assertEquals("admin", publicador.nuevasVersiones.get(0).administradorAnterior());
        assertEquals(List.of("revisor1", "revisor2"), publicador.nuevasVersiones.get(0).revisoresAnteriores());
        assertEquals(1, asignacion.listarPendientes().size());
    }

    @Test
    @DisplayName("HU-6: el historial muestra las dos versiones, la mas reciente primero")
    void dosVersiones() {
        rondaRechazada();
        asignacion.registrarPendiente(Dobles.eventoEnvio("p1", "autor1"));
        List<Revision> r2 = asignacion.asignar("p1", List.of("revisor3"), "admin");

        List<RondaRevision> rondas = historial.historial("p1");
        assertEquals(2, rondas.size());
        assertEquals(2, rondas.get(0).getRonda());
        assertEquals(RondaRevision.EN_CURSO, rondas.get(0).getResultado());
        assertFalse(rondas.get(0).estaTerminada());

        evaluacion.evaluar(r2.get(0).getId(), "revisor3", Decision.APROBAR, "Corregida");
        assertEquals("APROBADA", historial.historial("p1").get(0).getResultado());
        assertEquals("RECHAZADA", historial.historial("p1").get(1).getResultado());
    }

    @Test
    @DisplayName("Un evento de envio repetido no crea otra version ni notifica")
    void eventoRepetido() {
        asignacion.registrarPendiente(Dobles.eventoEnvio("p1", "autor1"));
        asignacion.registrarPendiente(Dobles.eventoEnvio("p1", "autor1"));
        assertTrue(publicador.nuevasVersiones.isEmpty());
    }
}
