package com.crediya.request.api;

import com.crediya.request.model.loantype.LoanType;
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

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class LoanTypeRouterRest {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = LoanTypeHandler.RUTA_TIPO_PRESTAMO,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.POST,
                    beanClass = LoanTypeHandler.class,
                    beanMethod = "listenSaveLoanType",
                    operation = @Operation(
                            operationId = "crearTipoPrestamo",
                            summary = "Crear nuevo tipo de préstamo",
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(schema = @Schema(implementation = LoanType.class))
                            ),
                            responses = {@ApiResponse(responseCode = "201", description = "Tipo de préstamo creado")}
                    )
            ),
            @RouterOperation(
                    path = LoanTypeHandler.RUTA_TIPO_PRESTAMO,
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = LoanTypeHandler.class,
                    beanMethod = "listenFindAllLoanTypes",
                    operation = @Operation(
                            operationId = "listarTiposPrestamo",
                            summary = "Listar todos los tipos de préstamo",
                            responses = {@ApiResponse(responseCode = "200", description = "Lista de tipos de préstamo",
                                    content = @Content(schema = @Schema(implementation = LoanType.class)))}
                    )
            ),
            @RouterOperation(
                    path = LoanTypeHandler.RUTA_TIPO_PRESTAMO + "/{id}",
                    produces = {MediaType.APPLICATION_JSON_VALUE},
                    method = RequestMethod.GET,
                    beanClass = LoanTypeHandler.class,
                    beanMethod = "listenFindLoanTypeById",
                    operation = @Operation(
                            operationId = "obtenerTipoPrestamoPorId",
                            summary = "Obtener un tipo de préstamo por ID",
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Tipo de préstamo encontrado"),
                                    @ApiResponse(responseCode = "404", description = "No encontrado")
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> loanTypesRoutes(LoanTypeHandler loanTypeHandler) {
        return route(POST(LoanTypeHandler.RUTA_TIPO_PRESTAMO), loanTypeHandler::listenSaveLoanType)
                .andRoute(GET(LoanTypeHandler.RUTA_TIPO_PRESTAMO), loanTypeHandler::listenFindAllLoanTypes)
                .andRoute(GET(LoanTypeHandler.RUTA_TIPO_PRESTAMO + "/{id}"), loanTypeHandler::listenFindLoanTypeById);
    }
}
