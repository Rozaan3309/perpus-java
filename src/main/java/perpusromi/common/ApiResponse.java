package perpusromi.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ApiResponse<T> {
    private Status status;
    private T data;

    public ApiResponse() {
    }

    public ApiResponse(Status status, T data) {
        this.status = status;
        this.data = data;
    }

    public static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ApiResponse<>(new Status(200, message), data));
    }

    public static <T> ResponseEntity<ApiResponse<T>> created(String message, T data) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(new Status(201, message), data));
    }

    public static <T> ResponseEntity<ApiResponse<T>> badRequest(String message) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(new Status(400, message), null));
    }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
