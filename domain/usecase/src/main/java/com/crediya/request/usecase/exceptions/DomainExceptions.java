package com.crediya.request.usecase.exceptions;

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

    public DomainExceptions(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static class NotFound extends DomainExceptions {
        public NotFound(String message) {
            super("NOT_FOUND", message);
        }
    }

    public static class LoanTypeDoesNotExist extends DomainExceptions {
        public LoanTypeDoesNotExist(String msg) {
            super("LOAN_TYPE_DOES_NOT_EXIST", msg);
        }
    }

    public static class RequiredInformation extends DomainExceptions {
        public RequiredInformation(String msg) {
            super("REQUIRED_INFORMATION", msg);
        }
    }

    public static class AmountOutOfRange extends DomainExceptions {
        public AmountOutOfRange(String msg) {
            super("AMOUNT_OUT_OF_RANGE", msg);
        }
    }
}
