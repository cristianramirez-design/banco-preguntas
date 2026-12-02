package co.edu.unicauca.bancopreguntas.revision.infraestructura.entrada.rest.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * El tamano de la lista (1 a 3) lo valida el dominio para devolver el mensaje exacto de la HU-4.
 * administrador es opcional: con seguridad activa se toma del token (encabezado X-Usuario).
 */
public record AsignacionRequest(@NotBlank String preguntaId, List<String> revisores, String administrador) {
}
