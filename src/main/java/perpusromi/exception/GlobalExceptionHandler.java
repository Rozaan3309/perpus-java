package perpusromi.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import perpusromi.common.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<ApiResponse<Void>> handleServiceException(ServiceException ex) {
        return ApiResponse.badRequest(ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplikat(DataIntegrityViolationException ex) {
        return ApiResponse.badRequest("Data tidak valid atau duplikat (nilai unik sudah dipakai)");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleBodyTidakValid(HttpMessageNotReadableException ex) {
        return ApiResponse.badRequest("Format request body tidak valid");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTipeParameter(MethodArgumentTypeMismatchException ex) {
        return ApiResponse.badRequest("Parameter '" + ex.getName() + "' tidak valid");
    }
}
