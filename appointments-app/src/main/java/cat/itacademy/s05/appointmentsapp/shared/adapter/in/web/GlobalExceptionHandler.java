package cat.itacademy.s05.appointmentsapp.shared.adapter.in.web;

import cat.itacademy.s05.appointmentsapp.carehome.application.CareHomeNameAlreadyExistsException;
import cat.itacademy.s05.appointmentsapp.identity.application.EmailAlreadyExistsException;
import cat.itacademy.s05.appointmentsapp.staff.application.CareHomeNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler
    ProblemDetail handleAuthentication(AuthenticationException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "Authentication required"
        );
    }

    @ExceptionHandler
    ProblemDetail handleAccessDenied(AccessDeniedException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "Permission denied"
        );
    }

    @ExceptionHandler
    ProblemDetail handleUnexpected(Exception e) {
        log.error("Unexpected error", e);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error"
        );
    }

    @ExceptionHandler
    ProblemDetail handleInvalidRequest(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Invalid request data"
        );
    }

    @ExceptionHandler
    ProblemDetail handleDuplicateNames(CareHomeNameAlreadyExistsException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Care home name already exists"
        );
    }

    @ExceptionHandler
    ProblemDetail handleNonExistingHome(CareHomeNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, "Care home not found"
        );
    }

    @ExceptionHandler
    ProblemDetail handleExistingEmail(EmailAlreadyExistsException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Email already exists"
        );
    }
}
