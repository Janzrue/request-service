package com.crediya.request.api.dto;

import lombok.Data;

@Data
public class DecisionDTO {

    // Id de la solicitud a decidir (obligatorio).
    private Long idApplication;

    // Debe ser "APROBADA" o "RECHAZADA" (coincide con tu enum CodeState).
    private String decision;

    // Observaciones del asesor (opcional).
    private String observations;
}
