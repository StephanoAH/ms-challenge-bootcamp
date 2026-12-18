package com.pragma.bootcamp.infrastructure.entrypoints;

import com.pragma.bootcamp.infrastructure.entrypoints.dto.BootcampRequestDTO;
import com.pragma.bootcamp.infrastructure.entrypoints.handler.BootcampHandlerImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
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
                            requestBody = @RequestBody(required = true, content = @Content(schema = @Schema(implementation = BootcampRequestDTO.class))),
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
                            tags = {"Bootcamps"},
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Bootcamps consultados exitosamente")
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
                            summary = "Eliminar bootcamp y capacidades/tecnologías sin referencias (HU 6)",
                            tags = {"Bootcamps"},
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
