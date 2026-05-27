package com.example.financial.insurance.policyapplication.application.internal.commandservices;

import com.example.financial.insurance.common.code.ApiCode;
import com.example.financial.insurance.common.exception.BusinessRuleException;
import com.example.financial.insurance.common.exception.ErrorInputException;
import com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity;
import com.example.financial.insurance.policyapplication.domain.enums.ApplicationStatus;
import com.example.financial.insurance.policyapplication.infrastructure.repository.InsuranceApplicationRepository;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationReviewCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationReviewCommandRespDto;
import com.example.financial.insurance.policyapplication.interfaces.transform.InsuranceApplicationConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class POL_APP_APRVCommandService {

    private final InsuranceApplicationRepository insuranceApplicationRepository;
    private final InsuranceApplicationConverter insuranceApplicationConverter;

    @Transactional
    public InsuranceApplicationReviewCommandRespDto reviewApplication(InsuranceApplicationReviewCommandReqDto reqDto, String reviewedBy) {
        PolicyApplicationEntity existingApplication = insuranceApplicationRepository.findApplicationById(reqDto.getApplicationId())
                .orElseThrow(() -> new ErrorInputException(ApiCode.APPLICATION_NOT_FOUND.getCode(), ApiCode.APPLICATION_NOT_FOUND.getMessage()));

        validateReviewStatus(reqDto);
        validateReviewable(existingApplication);
        validateDocuments(reqDto);

        LocalDateTime reviewTime = LocalDateTime.now();

        PolicyApplicationEntity reviewTarget = insuranceApplicationConverter.toReviewPolicyApplicationEntity(
                existingApplication,
                reqDto,
            reviewTime,
            reviewedBy
        );

        int updatedRows = insuranceApplicationRepository.updateApplicationReview(reviewTarget);
        if (updatedRows == 0) {
            throw new BusinessRuleException(ApiCode.APPLICATION_REVIEWED.getCode(), ApiCode.APPLICATION_REVIEWED.getMessage());
        }

        return insuranceApplicationConverter.toReviewCommandRespDto(existingApplication, reviewTarget, reqDto.getDocumentsConfirmed());
    }

    public InsuranceApplicationReviewCommandRespDto reviewApplication(InsuranceApplicationReviewCommandReqDto reqDto) {
        return reviewApplication(reqDto, reqDto.getReviewedBy());
    }

    private void validateReviewStatus(InsuranceApplicationReviewCommandReqDto reqDto) {
        if (reqDto.getTargetStatus() != ApplicationStatus.APPROVED
                && reqDto.getTargetStatus() != ApplicationStatus.REJECTED) {
            throw new BusinessRuleException(ApiCode.REVIEW_STATUS_INVALID.getCode(), ApiCode.REVIEW_STATUS_INVALID.getMessage());
        }
        if (reqDto.getTargetStatus() == ApplicationStatus.REJECTED
                && (reqDto.getRejectionReason() == null || reqDto.getRejectionReason().isBlank())) {
            throw new BusinessRuleException(ApiCode.REVIEW_REASON_REQUIRED.getCode(), ApiCode.REVIEW_REASON_REQUIRED.getMessage());
        }
    }

    private void validateReviewable(PolicyApplicationEntity existingApplication) {
        if (existingApplication.getApplicationStatus() != ApplicationStatus.PENDING) {
            throw new BusinessRuleException(ApiCode.APPLICATION_REVIEWED.getCode(), ApiCode.APPLICATION_REVIEWED.getMessage());
        }
    }

    private void validateDocuments(InsuranceApplicationReviewCommandReqDto reqDto) {
        if (!Boolean.TRUE.equals(reqDto.getDocumentsConfirmed())) {
            throw new BusinessRuleException(ApiCode.DOCUMENTS_INCOMPLETE.getCode(), ApiCode.DOCUMENTS_INCOMPLETE.getMessage());
        }
    }
}