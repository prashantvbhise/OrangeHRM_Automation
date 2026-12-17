package api;

/** A call to OrangeHRM's REST API that failed: an error status, a response that isn't JSON, or no connection. */
public class ApiException extends RuntimeException {

	public ApiException(String message) {
		super(message);
	}

	public ApiException(String message, Throwable cause) {
		super(message, cause);
	}
}
