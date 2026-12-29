package se.tobias.flowdesk.analytics.common.exception;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // case-service answered 400, e.g. for an unknown case type
    @ExceptionHandler(HttpClientErrorException.BadRequest.class)
    public ProblemDetail handleBadRequest(HttpClientErrorException.BadRequest e) {
        logger.warn(e.getMessage());

        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "case-service rejected the request");
    }

    // Timeout, connection refused or an unexpected answer
    @ExceptionHandler(RestClientException.class)
    public ProblemDetail handleCaseServiceUnavailable(RestClientException e) {
        logger.error("Call to case-service failed", e);

        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "case-service is unavailable");
    }
}
