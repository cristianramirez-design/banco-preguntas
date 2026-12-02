package co.edu.unicauca.bancopreguntas.notificaciones.domain;

import co.edu.unicauca.bancopreguntas.notificaciones.domain.evento.NuevaVersionRecibidaEvento;
import co.edu.unicauca.bancopreguntas.notificaciones.domain.model.Mensaje;
import co.edu.unicauca.bancopreguntas.notificaciones.domain.plantilla.PlantillaNuevaVersion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** HU-6: notificacion de version mejorada (patron Template Method). */
class PlantillaNuevaVersionTest {

    private NuevaVersionRecibidaEvento evento() {
        return new NuevaVersionRecibidaEvento("p1", "A-0239", "¿Cual es el promedio?", "autor1", 2,
                List.of("revisor1", "revisor2"), "admin", LocalDateTime.now());
    }

    @Test
    @DisplayName("HU-6: avisa al administrador, a los revisores anteriores y al autor")
    void destinatarios() {
        List<Mensaje> m = new PlantillaNuevaVersion().generar(evento());

        assertEquals(4, m.size());
        assertEquals("admin", m.get(0).destinatarioLogin());
        assertEquals("revisor1", m.get(1).destinatarioLogin());
        assertEquals("autor1", m.get(3).destinatarioLogin());
        assertEquals(PlantillaNuevaVersion.TIPO, m.get(0).tipo());
    }

    @Test
    @DisplayName("HU-6: el texto cambia segun el papel de cada destinatario")
    void contenidoPorPapel() {
        List<Mensaje> m = new PlantillaNuevaVersion().generar(evento());

        assertTrue(m.get(0).asunto().contains("version 2"));
        assertTrue(m.get(0).cuerpo().contains("asignar revisores"));
        assertTrue(m.get(1).cuerpo().contains("historial"));
        assertTrue(m.get(3).cuerpo().contains("Su version 2"));
    }

    @Test
    @DisplayName("Sin administrador anterior se omite ese destinatario")
    void sinAdministrador() {
        NuevaVersionRecibidaEvento e = new NuevaVersionRecibidaEvento("p1", "A-0239", "¿Cual?", "autor1", 3,
                List.of(), null, LocalDateTime.now());
        assertEquals(1, new PlantillaNuevaVersion().generar(e).size());
    }
}
