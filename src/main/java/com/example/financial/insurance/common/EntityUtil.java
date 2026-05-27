package com.example.financial.insurance.common;

import com.example.financial.insurance.common.code.ApiCode;
import com.example.financial.insurance.common.exception.ErrorInputException;
import org.springframework.validation.BindingResult;

import java.util.stream.Collectors;

public final class EntityUtil {

    private EntityUtil() {
    }

    public static void validDto(BindingResult bindingResult) {
        if (!bindingResult.hasErrors()) {
            return;
        }

        String errorMessage = bindingResult.getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));

        throw new ErrorInputException(ApiCode.INPUT_INVALID.getCode(), errorMessage);
    }
}