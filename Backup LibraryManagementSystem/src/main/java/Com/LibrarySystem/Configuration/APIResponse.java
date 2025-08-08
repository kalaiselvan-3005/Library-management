package Com.LibrarySystem.Configuration;

import org.springframework.http.HttpStatus;

import Com.LibrarySystem.DTO.ResponseStatus;

public class APIResponse<T> {
	private HttpStatus status;
	private ResponseStatus message;
	private T object;

	public APIResponse(HttpStatus status, ResponseStatus message, T object) {
		this.status = status;
		this.message = message;
		this.object = object;
	}

	public HttpStatus getStatus() {
		return status;
	}

	public void setStatus(HttpStatus status) {
		this.status = status;
	}

	public ResponseStatus getMessage() {
		return message;
	}

	public void setMessage(ResponseStatus message) {
		this.message = message;
	}

	public T getObject() {
		return object;
	}

	public void setObject(T object) {
		this.object = object;
	}
}
