package com.crediya.request.usecase.exceptions;

import com.crediya.request.model.constants.ApplicationConstants;

/**
 * Clase base para excepciones de dominio.
 * Clase base para todas las excepciones de negocio (dominio).
 *
 * - Extiende de RuntimeException para que sean "unchecked".
 * - Agregamos un `code` que sirve para identificar el tipo de error.
 *   Ej: NOT_FOUND, VALIDATION_ERROR, etc.
 */

public abstract class DomainExceptions extends RuntimeException {

    private final String code;

    protected DomainExceptions(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static class NotFound extends DomainExceptions {
        public NotFound(String message) {
            super(ApplicationConstants.NOT_FOUND, message);
        }
    }

    public static class LoanTypeDoesNotExist extends DomainExceptions {
        public LoanTypeDoesNotExist(String msg) {
            super(ApplicationConstants.TIPO_PRESTAMO_NO_EXISTE, msg);
        }
    }

    public static class RequiredInformation extends DomainExceptions {
        public RequiredInformation(String msg) {
            super("REQUIRED_INFORMATION", msg);
        }
    }

    public static class AmountOutOfRange extends DomainExceptions {
        public AmountOutOfRange(String msg) {
            super(ApplicationConstants.MONTO_FUERA_DE_RANGO, msg);
        }
    }

    public static class ValidationException extends DomainExceptions {

        public ValidationException(String message) {
            super(ApplicationConstants.VALIDATION_ERROR, message);
        }
    }
}
