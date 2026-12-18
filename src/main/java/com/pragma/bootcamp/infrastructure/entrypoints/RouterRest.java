package com.pragma.bootcamp.infrastructure.entrypoints;

import com.pragma.bootcamp.infrastructure.entrypoints.dto.BootcampRequestDTO;
import com.pragma.bootcamp.infrastructure.entrypoints.handler.BootcampHandlerImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.queryParam;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {

    public static final String BOOTCAMPS_PATH = "/api/v1/bootcamps";
    public static final String BOOTCAMP_BY_ID_PATH = "/api/v1/bootcamps/{id}";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = BOOTCAMPS_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    consumes = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.POST,
                    beanClass = BootcampHandlerImpl.class,
                    beanMethod = "registerBootcamp",
                    operation = @Operation(
                            operationId = "registerBootcamp",
                            summary = "Registrar un nuevo bootcamp (HU 4 + reporte asíncrono HU 8)",
                            tags = {"Bootcamps"},
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            schema = @Schema(implementation = BootcampRequestDTO.class),
                                            examples = @ExampleObject(
                                                    name = "Crear Bootcamp (ADMIN)",
                                                    value = "{\"name\":\"Bootcamp Java Reactivo\",\"description\":\"Formación intensiva en Spring WebFlux y microservicios\",\"launchDate\":\"2026-06-01\",\"duration\":12,\"capabilityIds\":[1,2]}"
                                            )
                                    )
                            ),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Bootcamp creado exitosamente"),
                                    @ApiResponse(responseCode = "400", description = "Error de validación (1 a 4 capacidades, fecha, duración)"),
                                    @ApiResponse(responseCode = "409", description = "Nombre del bootcamp duplicado")
                            }
                    )
            ),
            @RouterOperation(
                    path = BOOTCAMPS_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = BootcampHandlerImpl.class,
                    beanMethod = "listBootcamps",
                    operation = @Operation(
                            operationId = "listBootcamps",
                            summary = "Listar bootcamps paginados y ordenados (HU 5)",
                            description = "Lista bootcamps de forma paginada ordenados por nombre (`name`) o cantidad de capacidades (`capabilityCount`). Si se envía `ids`, filtra por esos IDs.",
                            tags = {"Bootcamps"},
                            parameters = {
                                    @Parameter(in = ParameterIn.HEADER, name = "X-Message-Id", description = "Identificador opcional de trazabilidad", example = "trace-001"),
                                    @Parameter(in = ParameterIn.QUERY, name = "page", description = "Número de página (base 0)", example = "0"),
                                    @Parameter(in = ParameterIn.QUERY, name = "size", description = "Tamaño de página (1 a 100)", example = "10"),
                                    @Parameter(in = ParameterIn.QUERY, name = "sortBy", description = "Campo de ordenamiento: name o capabilityCount", example = "name"),
                                    @Parameter(in = ParameterIn.QUERY, name = "sortDirection", description = "Dirección de ordenamiento: asc o desc", example = "asc"),
                                    @Parameter(in = ParameterIn.QUERY, name = "ids", description = "(Opcional) IDs de bootcamps separados por coma para consulta directa", example = "")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Bootcamps consultados exitosamente")
                            }
                    )
            ),
            @RouterOperation(
                    path = BOOTCAMP_BY_ID_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = BootcampHandlerImpl.class,
                    beanMethod = "getBootcampById",
                    operation = @Operation(
                            operationId = "getBootcampById",
                            summary = "Consultar un bootcamp por ID",
                            tags = {"Bootcamps"},
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "id", required = true, description = "ID del bootcamp a consultar", example = "1")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Bootcamp consultado exitosamente"),
                                    @ApiResponse(responseCode = "404", description = "Bootcamp no encontrado")
                            }
                    )
            ),
            @RouterOperation(
                    path = BOOTCAMP_BY_ID_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.DELETE,
                    beanClass = BootcampHandlerImpl.class,
                    beanMethod = "deleteBootcamp",
                    operation = @Operation(
                            operationId = "deleteBootcamp",
                            summary = "Eliminar bootcamp y capacidades/tecnologías sin referencias (HU 6 - solo ADMIN)",
                            tags = {"Bootcamps"},
                            parameters = {
                                    @Parameter(in = ParameterIn.PATH, name = "id", required = true, description = "ID del bootcamp a eliminar", example = "1")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Bootcamp eliminado exitosamente"),
                                    @ApiResponse(responseCode = "404", description = "Bootcamp no encontrado")
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> routerFunction(BootcampHandlerImpl handler) {
        return route(POST(BOOTCAMPS_PATH), handler::registerBootcamp)
                .andRoute(GET(BOOTCAMPS_PATH).and(queryParam("ids", value -> true)), handler::getBootcampsByIds)
                .andRoute(GET(BOOTCAMPS_PATH), handler::listBootcamps)
                .andRoute(GET(BOOTCAMP_BY_ID_PATH), handler::getBootcampById)
                .andRoute(DELETE(BOOTCAMP_BY_ID_PATH), handler::deleteBootcamp);
    }
}
