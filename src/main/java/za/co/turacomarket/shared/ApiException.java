package za.co.turacomarket.shared;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/**
 * Throw this to answer a request with a Problem Details error, for example
 * {@code throw new ApiException(HttpStatus.NOT_FOUND, "Store not found")}.
 */
public class ApiException extends ErrorResponseException {

    public ApiException(HttpStatus status, String detail) {
        super(status, ProblemDetail.forStatusAndDetail(status, detail), null);
    }
}
