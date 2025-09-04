package com.crediya.request.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enum que define los estados posibles de una Solicitud.
 * Se usa para evitar "códigos mágicos" en el código y darles un significado claro.
 */

@Getter
@RequiredArgsConstructor
public enum StateCode {

    PENDIENTE_REVISION(1L),
    RECHAZADA(2L),
    REVISION_MANUAL(3L),
    APROBADA(4L);

    private final Long id;    // Identificador que se usará en BD como FK

    // Constructor privado que asigna el ID al enum
    public static StateCode fromId(Long id) {
        for (StateCode state : values()) {
            if (state.getId().equals(id)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Invalid state for id: " + id);
    }
}
