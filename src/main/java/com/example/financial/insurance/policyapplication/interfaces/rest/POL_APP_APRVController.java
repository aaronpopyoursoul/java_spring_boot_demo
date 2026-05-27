package com.example.financial.insurance.policyapplication.interfaces.rest;

import com.example.financial.insurance.common.EntityUtil;
import com.example.financial.insurance.common.ReturnMsg;
import com.example.financial.insurance.common.code.ApiCode;
import com.example.financial.insurance.common.exception.ApiException;
import com.example.financial.insurance.policyapplication.application.internal.commandservices.POL_APP_APRVCommandService;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationReviewCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationReviewCommandRespDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/insurance/policy-applications")
@Tag(name = "Insurance Policy Application Review", description = "REVIEWER operations for approving or rejecting pending applications")
public class POL_APP_APRVController {

    private final POL_APP_APRVCommandService polAppAprvCommandService;

    @PostMapping("/review")
        @Operation(
            summary = "Review life insurance policy application",
            description = "Requires REVIEWER role. reviewedBy is derived from the current Bearer token instead of client input.",
            security = {@SecurityRequirement(name = "bearerAuth")}
        )
    public ResponseEntity<ReturnMsg<InsuranceApplicationReviewCommandRespDto>> reviewApplication(
            @Valid @RequestBody InsuranceApplicationReviewCommandReqDto reqDto,
            BindingResult bindingResult
    ) {
        try {
            EntityUtil.validDto(bindingResult);
            String actor = resolveActor(reqDto.getReviewedBy());
            InsuranceApplicationReviewCommandRespDto responseDto = polAppAprvCommandService.reviewApplication(reqDto, actor);
            return ResponseEntity.ok(ReturnMsg.success(responseDto));
        } catch (ApiException apiException) {
            throw apiException;
        } catch (Exception exception) {
            throw new ApiException(ApiCode.SYSTEM_ERROR.getCode(), exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private String resolveActor(String fallbackActor) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? fallbackActor : authentication.getName();
    }
}