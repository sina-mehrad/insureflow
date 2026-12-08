package io.github.sinamehrad.insureflow.policy.adapter.in.web;

import io.github.sinamehrad.insureflow.policy.application.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PolicyExceptionHandler {

    @ExceptionHandler({PolicyNotFoundException.class, InsuranceOfferNotFoundException.class})
    public ResponseEntity<ProblemDetail> handleNotFound(RuntimeException exception) {
        return createProblem(HttpStatus.NOT_FOUND, exception);
    }

    @ExceptionHandler({PolicyAlreadyIssuedException.class, QuotationExpiredException.class})
    public ResponseEntity<ProblemDetail> handleConflict(RuntimeException exception) {
        return createProblem(HttpStatus.CONFLICT, exception);
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    public ResponseEntity<ProblemDetail> handlePaymentDeclined(PaymentDeclinedException exception) {
        return createProblem(HttpStatus.PAYMENT_REQUIRED, exception);
    }

    private ResponseEntity<ProblemDetail> createProblem(HttpStatus status, RuntimeException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status,
                exception.getMessage()
        );

        return ResponseEntity.status(status).body(problem);
    }

}
