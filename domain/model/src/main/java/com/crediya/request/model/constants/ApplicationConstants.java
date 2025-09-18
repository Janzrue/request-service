package com.crediya.request.model.constants;


import lombok.experimental.UtilityClass;

/**
 * Clase que centraliza todos los mensajes y constantes reutilizables
 * en la capa de ApplicationUseCase.
 */
@UtilityClass
public final class ApplicationConstants {


    // Mensajes de validación
    public static final String MSG_MANDATORY_FIELDS =
            "Amount, term, and email are required fields";
    public static final String MSG_LOAN_TYPE_REQUIRED =
            "You must indicate the type of loan.";
    public static final String MSG_EMAIL_NOT_FOUND =
            "The email address provided does not exist in the system.";
    public static final String MSG_LOAN_TYPE_NOT_FOUND =
            "Loan type not found";
    public static final String MSG_AMOUNT_OUT_OF_RANGE =
            "Amount outside the permitted range for this type of loan";
    public static final String MSG_APPLICATION_NOT_FOUND =
            "Application not found";
    public static final String MSG_APPLICATION_NOT_FOUND_EDIT =
            "Application not found for editing";
    public static final String MSG_EMAIL_NOT_EQUALS =
            "A customer can only create applications for themselves";

    // Logs
    public static final String LOG_START_CREATION =
            "Iniciando creación de Application para usuario: {}";
    public static final String LOG_USER_FOUND =
            "Usuario encontrado: {}";
    public static final String LOG_EMAIL_EXISTS =
            "Email existe en sistema: {}";
    public static final String LOG_APP_CREATED =
            "Application creada con ID: {}";
    public static final String LOG_CREATION_ERROR =
            "Error al crear Application: {}";

    // ===================== CÓDIGOS =====================
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String LOAN_TYPE_DOES_NOT_EXIST = "LOAN_TYPE_DOES_NOT_EXIST";
    public static final String AMOUNT_OUT_OF_RANGE = "AMOUNT_OUT_OF_RANGE";
    public static final String INVALID_TERM = "INVALID_TERM";
    public static final String REQUIRED_DATA = "REQUIRED_DATA";
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";

    // ===================== MENSAJES =====================
    public static final String MSG_NOT_FOUND = "The requested resource was not found";
    public static final String MSG_LOAN_TYPE_DOES_NOT_EXIST = "The specified loan type does not exist";
    public static final String MSG_TERM_INVALID = "The specified term is not valid";
    public static final String MSG_REQUIRED_DATA = "Required information is missing to process the request";
    public static final String MSG_VALIDATION_ERROR = "Validation errors were found in the data provided";


    // ===================== LOAN TYPE =====================

    public static final String NAME_ALREADY_EXISTS = "There is already a loan type with that name";
    public static final String LOAN_TYPE_NOT_FOUND = "Loan type not found";
    public static final String NAME_REQUIRED = "The name is mandatory";
    public static final String AMOUNTS_REQUIRED = "Minimum and maximum amounts are mandatory";
    public static final String MIN_AMOUNT_NEGATIVE = "The minimum amount cannot be negative.";
    public static final String MAX_AMOUNT_INVALID = "The maximum amount must be >= minimum amount";
    public static final String INTEREST_REQUIRED = "The interest rate must be > 0";
    public static final String LOG_SAVE_LOANTYPE = "Saving LoanType: {}";
    public static final String LOG_LOANTYPE_SAVE = "LoanType saved with ID: {}";

    public static final String LOG_FOUND_BY_ID = "Searching for LoanType with ID: {}";
    public static final String LOG_LOANTYPE_FOUND = "LoanType found: {}";
    public static final String LOG_LOANTYPE_NO_FOUND = "LoanType not found with ID: {}";

    public static final String LOG_LIST_LOAN = "Listing all types of loans";
    public static final String LOG_LOANTYPE_LIST = "LoanType listed: {}";

    public static final String LOG_VERIFICate_EXISTEN_BY_ID = "Verifying existence of LoanType with ID: {}";
    public static final String LOG_EXIST_NY_ID = "There is a LoanType with ID {}: {}";

    public static final String LOG_VERIFICATE_EXISTEN_BY_NAME = "VVerifying existence of LoanType with name: {}";
    public static final String LOG_EXIST_BY_NAME = "There is a LoanType named ‘{}’: {}";

    public static final String ERROR_NAME_DESCRIPTION_REQUIRED = "Name and description are required.";

    // ===================== USER CLIENT REST =====================

    public static final String LOG_GET_USER = "Querying user by ID: {} with token";
    public static final String LOG_USER_FOUND_OK = "User found: {}";
    public static final String LOG_ERROR_CONSULTA_USER = "Error querying user: {}";

    public static final String LOG_VERIFICATE_EMAIL = "Verifying email address: {} with token";
    public static final String LOG_EMAIL_EXIST = "Email {} exists: {}";
    public static final String LOG_ERROR_VERIFICATE_EMAIL = "Error verifying email: {}";

    public static final String AUTH_HEADER_PREFIX = "Bearer ";
    public static final String URI_GET_USER_BY_ID = "/api/v1/users/{id}";
    public static final String URI_EXISTS_EMAIL = "/api/v1/users/exists/email/{email}";

    // ===================== APPLICATION=====================
    public static final String LOG_SAVE_APPLICATION = "Saving Application: {}";
    public static final String LOG_APPLICATION_SAVE = "Application saved with ID: {}";

    public static final String LOG_LIST_ALL = "Listing all Applications";
    public static final String LOG_APPLICATION_LIST = "Application listed: {}";


    // Rutas
    public static final String APPLICATION_PATH = "/api/v1/applications";
    public static final String REVIEW_APPLICATION_PATH = "/api/v1/applications/review";

    // Logs generales
    public static final String LOG_APPLICATION_RECEIVED_CREATE = "Application received to create new Application";
    public static final String LOG_BODY_RECEIVED = "BODY Received: {}";
    public static final String LOG_LIST_APPLICATIONS = "Application to list all requests";
    public static final String LOG_LISTING_APPLICATIONS_STATUS = "List of applications by status: {}";
    public static final String LOG_INVALID_STATUS = "Invalid status received: {}. It will be used PENDIENTE_REVISION";
    public static final String LOG_APPLICATION_GET_ID = "Application to obtain a request with ID: {}";
    public static final String LOG_APPLICATION_EDIT = "Application to edit request";
    public static final String LOG_APPLICATION_DELETE = "Application to delete request with ID: {}";
    public static final String LOG_ERROR_LISTING_APPLICATIONS = "Error listing applications under review: {}";

    // Mensajes de error HTTP / validaciones
    public static final String MSG_NO_TOKEN = "No authentication token was provided";
    public static final String MSG_TOKEN_INVALID = "Invalid token";
    public static final String MSG_NO_PERMISSIONS = "You do not have permission to access this resource.";
    public static final String LOG_APPLICATION_FOUND = "Application found: {}";
    public static final String LOG_APPLICATION_NOT_FOUND = "Application not found with ID: {}";

    public static final String LOG_DELETE_BY_ID = "Removing Application with ID: {}";
    public static final String LOG_APPLICATION_DELETED = "Application deleted with ID: {}";

    public static final String LOG_LISTING_BY_STATES = "Listing requests with statuses: {}";
    public static final String LOG_APPLICATION_FOR_REVIEW = "Application for review: {}";

    // Ruta singular para decisiones
    public static final String RUTA_SOLICITUD_DECISION = "/api/v1/applications"; // Nuevo endpoint PUT para aprobar/rechazar

    // Mensajes para flujo de decisión
    public static final String MSG_DECISION_ALLOWED = "Only APROBADA or RECHAZADA decisions are allowed.";
    public static final String MSG_DECISION_FORBIDDEN = "You do not have permission to make decisions.";
    public static final String MSG_DECISION_PROCESS_ERROR = "An error occurred while processing the decision";

    // Logs específicos de flujo de decisión
    public static final String LOG_DECISION_RECEIVED = "[HANDLER] Request for decision received";
    public static final String LOG_DECISION_APPLY = "[USECASE] Decision applied idApp={} newStatus={} corr={}";
    public static final String LOG_DECISION_ERROR = "[USECASE] Error applying decision idApp={} corr={} err={}";

    // Logs para integración con SQS
    public static final String LOG_SQS_PUBLISHING = "[SQS] Publishing decision idApp={} decision={} corr={}";
    public static final String LOG_SQS_PUBLISHED = "[SQS] Published decision idApp={} messageId={}";
    public static final String LOG_SQS_PUBLISH_ERROR = "[SQS] Error publishing decision idApp={} corr={} err={}";

    // ===== Headers HTTP para trazabilidad
    public static final String HDR_AUTHORIZATION = "Authorization";       // Header estándar para token Bearer
    public static final String HDR_CORRELATION_ID = "X-Correlation-Id";   // Header para trazabilidad en logs

    // ===== Log para token ausente
    public static final String LOG_MISSING_BEARER = "No token received or invalid format";
}