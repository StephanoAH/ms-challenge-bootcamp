package com.pragma.bootcamp.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum TechnicalMessage {

    INTERNAL_ERROR("500", "Ocurrió un error interno, por favor intente nuevamente", ""),
    INTERNAL_ERROR_IN_ADAPTERS("500", "Ocurrió un error al comunicarse con la base de datos o un servicio externo", ""),
    INVALID_REQUEST("400", "Solicitud inválida, por favor verifique los datos enviados", ""),
    INVALID_PARAMETERS("400", "Parámetros inválidos, por favor verifique los datos enviados", ""),
    BOOTCAMP_CREATED("201", "Bootcamp creado exitosamente", ""),
    BOOTCAMPS_FOUND("200", "Bootcamps consultados exitosamente", ""),
    BOOTCAMP_FOUND("200", "Bootcamp consultado exitosamente", ""),
    BOOTCAMP_DELETED("200", "Bootcamp y sus capacidades/tecnologías sin referencias eliminados exitosamente", ""),
    BOOTCAMP_ALREADY_EXISTS("409", "El nombre del bootcamp ya se encuentra registrado", "name"),
    BOOTCAMP_NOT_FOUND("404", "El bootcamp solicitado no existe", "id"),
    BOOTCAMP_NAME_REQUIRED("400", "El nombre del bootcamp es obligatorio", "name"),
    BOOTCAMP_NAME_MAX_LENGTH("400", "El nombre del bootcamp no puede superar los 100 caracteres", "name"),
    BOOTCAMP_DESCRIPTION_REQUIRED("400", "La descripción del bootcamp es obligatoria", "description"),
    BOOTCAMP_DESCRIPTION_MAX_LENGTH("400", "La descripción del bootcamp no puede superar los 255 caracteres", "description"),
    BOOTCAMP_LAUNCH_DATE_REQUIRED("400", "La fecha de lanzamiento del bootcamp es obligatoria", "launchDate"),
    BOOTCAMP_DURATION_INVALID("400", "La duración del bootcamp debe ser mayor a 0", "duration"),
    BOOTCAMP_MIN_CAPABILITIES("400", "Un bootcamp debe tener mínimo 1 capacidad asociada", "capabilityIds"),
    BOOTCAMP_MAX_CAPABILITIES("400", "Un bootcamp puede tener máximo 4 capacidades asociadas", "capabilityIds"),
    BOOTCAMP_DUPLICATE_CAPABILITIES("400", "Un bootcamp no puede tener capacidades repetidas", "capabilityIds"),
    CAPABILITIES_NOT_FOUND("404", "Una o más capacidades asociadas no existen", "capabilityIds"),
    INVALID_PAGINATION("400", "Los parámetros de paginación son inválidos (page >= 0, size entre 1 y 100)", "page"),
    INVALID_SORT_FIELD("400", "El campo de ordenamiento debe ser 'name' o 'capabilityCount'", "sortBy"),
    INVALID_SORT_DIRECTION("400", "La dirección de ordenamiento debe ser 'asc' o 'desc'", "sortDirection");

    private final String code;
    private final String message;
    private final String param;
}
