package edu.yeditepe.comp301.station.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;

/**
 * Returns every error as an RFC 7807 problem detail ({@code application/problem+json}).
 * <p>
 * Extending {@link ResponseEntityExceptionHandler} also turns Spring MVC's own errors
 * (unknown route, malformed parameter, unsupported method, ...) into problem details.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    static final URI TYPE_NOT_FOUND = URI.create("/problems/resource-not-found");
    static final URI TYPE_UNAVAILABLE = URI.create("/problems/charging-point-unavailable");
    static final URI TYPE_CONCURRENT_UPDATE = URI.create("/problems/concurrent-update");
    static final URI TYPE_INTERNAL_ERROR = URI.create("/problems/internal-error");

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setType(TYPE_NOT_FOUND);
        problem.setTitle("Resource not found");
        return problem;
    }

    @ExceptionHandler(ChargingPointUnavailableException.class)
    public ProblemDetail handleUnavailable(ChargingPointUnavailableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setType(TYPE_UNAVAILABLE);
        problem.setTitle("Charging point is not available");
        problem.setProperty("pointId", ex.getPointId());
        problem.setProperty("currentStatus", ex.getCurrentStatus());
        return problem;
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(ObjectOptimisticLockingFailureException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The charging point was modified by another request. Reload it and try again.");
        problem.setType(TYPE_CONCURRENT_UPDATE);
        problem.setTitle("Concurrent update");
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred.");
        problem.setType(TYPE_INTERNAL_ERROR);
        problem.setTitle("Internal server error");
        return problem;
    }
}
