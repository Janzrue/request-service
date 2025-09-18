package com.crediya.request.api;

import com.crediya.request.model.application.Application;
import com.crediya.request.model.constants.ApplicationConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
@Tag(name = "Solicitudes API", description = "Operaciones CRUD para solicitudes de crédito")
public class ApplicationRouterRest {


    @Bean
    @RouterOperations({
            // CREATE
            @RouterOperation(
                    path = ApplicationConstants.APPLICATION_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.POST,
                    beanClass = ApplicationHandler.class,
                    beanMethod = "listenSaveApplication",
                    operation = @Operation(
                            operationId = "crearSolicitud",
                            summary = "Crear nueva solicitud",
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            schema = @Schema(implementation = Application.class),
                                            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                                                    value = "{\n" +
                                                            "  \"id\": 123,\n" +
                                                            "  \"amount\": 5000,\n" +
                                                            "  \"termInMonths\": 12,\n" +
                                                            "  \"userEmail\": \"usuario@correo.com\",\n" +
                                                            "  \"idUser\": 45,\n" +
                                                            "  \"idLoanType\": 2,\n" +
                                                            "  \"idStatus\": 1\n" +
                                                            "}"
                                            ))
                            ),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Application creada exitosamente")
                            }
                    )
            ),
            // LIST
            @RouterOperation(
                    path = ApplicationConstants.APPLICATION_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = ApplicationHandler.class,
                    beanMethod = "listenFindAllApplications",
                    operation = @Operation(
                            operationId = "listarSolicitudes",
                            summary = "Obtener todas las solicitudes",
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Lista de solicitudes",
                                            content = @Content(schema = @Schema(implementation = Application.class)))
                            }
                    )
            ),
            // GET BY ID
            @RouterOperation(
                    path = ApplicationConstants.APPLICATION_PATH + "/{id}",
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = ApplicationHandler.class,
                    beanMethod = "getById",
                    operation = @Operation(
                            operationId = "listenFindApplicationById",
                            summary = "Obtener una solicitud por su ID",
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Application encontrada"),
                                    @ApiResponse(responseCode = "404", description = "Application no encontrada")
                            }
                    )
            ),
            // UPDATE
            @RouterOperation(
                    path =ApplicationConstants.APPLICATION_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.PUT,
                    beanClass = ApplicationHandler.class,
                    beanMethod = "listenEditApplication",
                    operation = @Operation(
                            operationId = "editarSolicitud",
                            summary = "Editar solicitud existente",
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Application actualizada"),
                                    @ApiResponse(responseCode = "404", description = "Application no encontrada")
                            }
                    )
            ),
            // DELETE
            @RouterOperation(
                    path = ApplicationConstants.APPLICATION_PATH + "/{id}",
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.DELETE,
                    beanClass = ApplicationHandler.class,
                    beanMethod = "listenDeleteApplicationById",
                    operation = @Operation(
                            operationId = "eliminarSolicitud",
                            summary = "Eliminar solicitud por ID",
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Application eliminada"),
                                    @ApiResponse(responseCode = "404", description = "Application no encontrada")
                            }
                    )
            ),
            // REVIEW
            @RouterOperation(
                    path = ApplicationConstants.REVIEW_APPLICATION_PATH,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = ApplicationHandler.class,
                    beanMethod = "listReviewApplication",
                    operation = @Operation(
                            operationId = "listarSolicitudesRevision",
                            summary = "Listar solicitudes en revisión manual",
                            description = "Si no se envía `estado` muestra por defecto PENDIENTE_REVISION",
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Lista de solicitudes en revisión")
                            }
                    )
            ),
            @RouterOperation(
                    path = ApplicationConstants.RUTA_SOLICITUD_DECISION,   // "/api/v1/solicitud"
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.PUT,
                    beanClass = ApplicationHandler.class,
                    beanMethod = "listenDecide",
                    operation = @Operation(
                            operationId = "decideApplication",
                            summary = "Aprobar o rechazar solicitud (rol ASESOR)",
                            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                    required = true,
                                    content = @Content(schema = @Schema(implementation = com.crediya.request.api.dto.DecisionDTO.class))
                            ),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Decisión aplicada y evento encolado"),
                                    @ApiResponse(responseCode = "401", description = "No autorizado"),
                                    @ApiResponse(responseCode = "403", description = "Sin permisos"),
                                    @ApiResponse(responseCode = "404", description = "No encontrado")
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse>applicationRoutes(ApplicationHandler handler) {
        return route(POST(ApplicationConstants.APPLICATION_PATH), handler::listenSaveApplication)
                .andRoute(GET(ApplicationConstants.REVIEW_APPLICATION_PATH), handler::listReviewApplication) // ✅ Aquí la nueva ruta
                .andRoute(GET(ApplicationConstants.APPLICATION_PATH), handler::listenFindAllApplications)
                .andRoute(GET(ApplicationConstants.APPLICATION_PATH + "/{id}"), handler::listenFindApplicationById)
                .andRoute(PUT(ApplicationConstants.APPLICATION_PATH), handler::listenEditApplication)
                .andRoute(PUT(ApplicationConstants.RUTA_SOLICITUD_DECISION), handler::listenDecide) // Nueva ruta para decisiones
                .andRoute(DELETE(ApplicationConstants.APPLICATION_PATH + "/{id}"), handler::listenDeleteApplicationById);
    }
}
