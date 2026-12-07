package io.github.sinamehrad.insureflow.identity.adapter.in.web;

import io.github.sinamehrad.insureflow.identity.application.exception.EmailAlreadyRegisteredException;
import io.github.sinamehrad.insureflow.identity.application.exception.InvalidCredentialsException;
import io.github.sinamehrad.insureflow.identity.application.exception.PasswordPolicyViolationException;
import io.github.sinamehrad.insureflow.identity.domain.exception.InvalidEmailAddressException;
import io.github.sinamehrad.insureflow.quotation.application.exception.NoAvailableInsuranceProductsException;
import io.github.sinamehrad.insureflow.quotation.application.exception.QuotationNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
public class IdentityExceptionHandler {

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateEmail(EmailAlreadyRegisteredException exception,
                                                              HttpServletRequest request) {
        return createProblem(
                HttpStatus.CONFLICT,
                "Email already registered",
                "An account with this email address already exists.",
                request);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleInvalidCredentials(InvalidCredentialsException exception,
                                                                  HttpServletRequest request) {
        return createProblem(
                HttpStatus.UNAUTHORIZED,
                "Authentication failed",
                "Invalid email or password.",
                request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationErrors(MethodArgumentNotValidException exception,
                                                                HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail
                .forStatusAndDetail(HttpStatus.BAD_REQUEST, "One or more request fields are invalid.");

        problem.setTitle("Validation failed");
        problem.setInstance(URI.create(request.getRequestURI()));

        List<Map<String, String>> errors =
                exception.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(error -> Map.of(
                                "field", error.getField(),
                                "message", Objects.requireNonNullElse(
                                        error.getDefaultMessage(),
                                        "Invalid value"
                                )
                        ))
                        .toList();

        problem.setProperty("errors", errors);

        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleMalformedRequest(HttpMessageNotReadableException exception,
                                                                HttpServletRequest request) {
        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Malformed request",
                "The request body is missing or contains invalid JSON.",
                request);
    }

    @ExceptionHandler(InvalidEmailAddressException.class)
    public ResponseEntity<ProblemDetail> handleInvalidEmail(InvalidEmailAddressException exception,
                                                            HttpServletRequest request) {
        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Invalid email address",
                "The supplied email address is invalid.",
                request);
    }

    @ExceptionHandler(PasswordPolicyViolationException.class)
    public ResponseEntity<ProblemDetail> handlePasswordPolicyViolation(PasswordPolicyViolationException exception,
                                                                       HttpServletRequest request) {
        return createProblem(
                HttpStatus.BAD_REQUEST,
                "Password policy violation",
                "The password does not meet the required policy.",
                request
        );
    }

    @ExceptionHandler(QuotationNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleQuotationNotFound(QuotationNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(NoAvailableInsuranceProductsException.class)
    public ResponseEntity<ProblemDetail> handleNoAvailableProducts(NoAvailableInsuranceProductsException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getMessage()
        );

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(problem);
    }

    private ResponseEntity<ProblemDetail> createProblem(HttpStatus status,
                                                        String title,
                                                        String detail,
                                                        HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);

        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));

        return ResponseEntity.status(status).body(problem);
    }

}
