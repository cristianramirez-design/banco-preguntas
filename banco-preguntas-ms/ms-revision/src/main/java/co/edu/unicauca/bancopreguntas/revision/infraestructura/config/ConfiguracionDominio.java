package co.edu.unicauca.bancopreguntas.revision.infraestructura.config;

import co.edu.unicauca.bancopreguntas.revision.domain.politica.IPoliticaDecision;
import co.edu.unicauca.bancopreguntas.revision.domain.politica.PoliticaDecisionFactory;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.salida.IDirectorioUsuarios;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.salida.IPreguntaPendienteRepositorio;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.salida.IPublicadorEventos;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.puerto.salida.IRevisionRepositorio;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.servicio.AsignacionService;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.servicio.EvaluacionService;
import co.edu.unicauca.bancopreguntas.revision.aplicacion.servicio.HistorialService;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Composition root de ms-revision (arquitectura hexagonal): aqui se conectan los adaptadores de
 * infraestructura con los casos de uso de la capa de aplicacion. Dominio y aplicacion no conocen Spring.
 */
@Configuration
public class ConfiguracionDominio {

    /** Factory Method: la politica de decision se elige por configuracion (revision.politica). */
    @Bean
    public IPoliticaDecision politicaDecision(@Value("${revision.politica:UNANIMIDAD}") String nombre) {
        return PoliticaDecisionFactory.crear(nombre);
    }

    @Bean
    public AsignacionService asignacionService(IPreguntaPendienteRepositorio pendientes,
                                               IRevisionRepositorio revisiones,
                                               IDirectorioUsuarios directorio,
                                               IPublicadorEventos publicador) {
        return new AsignacionService(pendientes, revisiones, directorio, publicador);
    }

    @Bean
    public EvaluacionService evaluacionService(IRevisionRepositorio revisiones,
                                               IPreguntaPendienteRepositorio pendientes,
                                               IPoliticaDecision politica,
                                               IPublicadorEventos publicador) {
        return new EvaluacionService(revisiones, pendientes, politica, publicador);
    }

    @Bean
    public HistorialService historialService(IRevisionRepositorio revisiones, IPoliticaDecision politica) {
        return new HistorialService(revisiones, politica);
    }

    @Bean
    public OpenAPI documentacionApi() {
        return new OpenAPI()
                // URL relativa: "Try it out" funciona igual desde el gateway (8080) o desde el servicio
                .addServersItem(new Server().url("/").description("Servidor actual"))
                // Seguridad: el boton Authorize de Swagger recibe el token JWT emitido por Keycloak
                .components(new Components().addSecuritySchemes("bearer-jwt", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"))
                .info(new Info()
                .title("ms-revision - Asignacion y Evaluacion")
                .version("3.0")
                .description("Bandeja de preguntas enviadas, asignacion de 1 a 3 revisores (HU-4) "
                        + "y evaluacion por parte del revisor (HU-5)."));
    }
}
