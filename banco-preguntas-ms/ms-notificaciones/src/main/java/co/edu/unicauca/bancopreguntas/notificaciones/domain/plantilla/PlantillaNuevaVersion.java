package co.edu.unicauca.bancopreguntas.notificaciones.domain.plantilla;

import co.edu.unicauca.bancopreguntas.notificaciones.domain.evento.NuevaVersionRecibidaEvento;

import java.util.ArrayList;
import java.util.List;

/**
 * HU-6: el autor envio una version mejorada. Avisa al administrador (debe asignar revisores de
 * nuevo), a los revisores de la version anterior (sus observaciones fueron atendidas) y al autor.
 */
public class PlantillaNuevaVersion extends PlantillaNotificacion<NuevaVersionRecibidaEvento> {

    public static final String TIPO = "NUEVA_VERSION";

    @Override
    protected String tipo() {
        return TIPO;
    }

    @Override
    protected List<Destinatario> destinatarios(NuevaVersionRecibidaEvento e) {
        List<Destinatario> lista = new ArrayList<>();
        lista.add(new Destinatario(e.administradorAnterior(), Papel.ADMINISTRADOR));
        if (e.revisoresAnteriores() != null) {
            e.revisoresAnteriores().forEach(r -> lista.add(new Destinatario(r, Papel.REVISOR)));
        }
        lista.add(new Destinatario(e.autorLogin(), Papel.AUTOR));
        return lista;
    }

    @Override
    protected String asunto(NuevaVersionRecibidaEvento e, Destinatario d) {
        return "Pregunta " + e.codigo() + ": nueva version " + e.version() + " enviada a revision";
    }

    @Override
    protected String contenido(NuevaVersionRecibidaEvento e, Destinatario d) {
        String base = "El autor corrigio la pregunta " + e.codigo() + " (\"" + e.enunciado() + "\") "
                + "a partir de las observaciones y envio la version " + e.version() + ".\n";
        return switch (d.papel()) {
            case ADMINISTRADOR -> base + "\nLa pregunta esta de nuevo en su bandeja para asignar revisores.";
            case REVISOR -> base + "\nUsted reviso la version anterior; sus observaciones quedaron en el historial.";
            case AUTOR -> "Su version " + e.version() + " de la pregunta " + e.codigo()
                    + " fue enviada a revision. Puede seguir el proceso en el historial de revisiones.";
        };
    }
}
