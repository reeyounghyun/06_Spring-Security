package com.bear.studyboard.common.error;

import com.bear.studyboard.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;



@RestControllerAdvice(basePackages = "com.bear.studyboard")
public class ApiExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<ErrorResponseDTO>> handleBusinessException(BusinessException exception) {

        return errorResponse(exception.getErrorCode(), exception.getMessage());
    }

    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ErrorResponseDTO>> handleException(Exception exception) {

        
        return errorResponse(ErrorCode.INTERNAL_ERROR, exception.getMessage());
    }

    
    private ResponseEntity<ApiResponse<ErrorResponseDTO>> errorResponse(ErrorCode errorCode, String detail) {

        HttpStatus status = errorCode.getHttpStatus();

        ErrorResponseDTO error = ErrorResponseDTO.of(errorCode,detail);

        return ResponseEntity.status(status)
                .body(ApiResponse.of(status, errorCode.getMessage(), error));
    }
}
