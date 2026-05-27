package com.example.financial.insurance.common.exception;

import com.example.financial.insurance.common.ReturnMsg;
import com.example.financial.insurance.common.code.ApiCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ReturnMsg<Object>> handleApiException(ApiException exception) {
        return ResponseEntity.status(exception.getHttpStatus())
                .body(ReturnMsg.failure(exception.getCode(), exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ReturnMsg<Object>> handleException(Exception exception) {
        return ResponseEntity.internalServerError()
                .body(ReturnMsg.failure(ApiCode.SYSTEM_ERROR.getCode(), exception.getMessage()));
    }
}