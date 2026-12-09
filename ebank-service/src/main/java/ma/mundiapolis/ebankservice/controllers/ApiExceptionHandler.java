package ma.mundiapolis.ebankservice.controllers;

import feign.FeignException;
import ma.mundiapolis.ebankservice.services.AccountNotFoundException;
import ma.mundiapolis.ebankservice.services.CustomerNotFoundException;
import ma.mundiapolis.ebankservice.services.CustomerServiceUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({AccountNotFoundException.class, CustomerNotFoundException.class})
    ProblemDetail notFound(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalidRequest(MethodArgumentNotValidException exception) {
        String detail = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst().orElse("Request validation failed");
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler(FeignException.class)
    ProblemDetail customerServiceUnavailable() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Customer service is unavailable");
    }

    @ExceptionHandler(CustomerServiceUnavailableException.class)
    ProblemDetail customerServiceCircuitOpen() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Customer service is temporarily unavailable");
    }
}
