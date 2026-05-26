package employee.management.system.exception;

import org.springframework.http.HttpStatus;
import lombok.Getter;

@Getter
public class HrmsException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus status;

    public HrmsException(String errorCode, String message, HttpStatus status) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }

    public static HrmsException notFound(String message) {
        return new HrmsException("NOT_FOUND", message, HttpStatus.NOT_FOUND);
    }

    public static HrmsException conflict(String errorCode, String message) {
        return new HrmsException(errorCode, message, HttpStatus.CONFLICT);
    }

    public static HrmsException badRequest(String errorCode, String message) {
        return new HrmsException(errorCode, message, HttpStatus.BAD_REQUEST);
    }

	public String getErrorCode() {
		return errorCode;
	}

	public HttpStatus getStatus() {
		return status;
	}
    
    
}
