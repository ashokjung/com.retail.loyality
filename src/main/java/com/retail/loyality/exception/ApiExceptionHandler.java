package com.retail.loyality.exception;

import com.retail.loyality.response.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ApiError handleCustomerNotFound(CustomerNotFoundException ex) {
        return ApiError.failure(ex.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    ApiError handleAuthentication(AuthenticationException ex) {
        return ApiError.failure(ex instanceof DisabledException ? "USER_DISABLED" : "INVALID_CREDENTIALS");
    }

    /** Details go to the log only, so internals are not leaked to clients. */
    @ExceptionHandler
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    ApiError handleUnexpected(Exception ex) {
        LOG.error("Unhandled exception", ex);
        return ApiError.failure("Internal server error");
    }

    /** Gives errors raised by Spring MVC itself (bad JSON, wrong method...) the same body as our own. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        var message = body instanceof ProblemDetail problem ? problem.getDetail() : ex.getMessage();
        return super.handleExceptionInternal(ex, ApiError.failure(message), headers, statusCode, request);
    }
}
