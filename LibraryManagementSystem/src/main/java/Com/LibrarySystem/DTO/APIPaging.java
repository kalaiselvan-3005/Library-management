package Com.LibrarySystem.DTO;

import org.springframework.http.HttpStatus;

public class APIPaging<T> {
    private HttpStatus status;
    private String message;
    private long totalRecords; 
    private long fetchedRecords; 
    private T object; 
    
    public APIPaging(HttpStatus status, String message, long totalRecords, long fetchedRecords, T data) {
        this.status = status;
        this.message = message;
        this.totalRecords = totalRecords;
        this.fetchedRecords = fetchedRecords;
        this.object = data;
    }

    // Getters and Setters
    public HttpStatus getStatus() {
        return status;
    }

    public void setStatus(HttpStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public long getFetchedRecords() {
        return fetchedRecords;
    }

    public void setFetchedRecords(long fetchedRecords) {
        this.fetchedRecords = fetchedRecords;
    }

    public T getData() {
        return object;
    }

    public void setData(T data) {
        this.object = data;
    }
}
