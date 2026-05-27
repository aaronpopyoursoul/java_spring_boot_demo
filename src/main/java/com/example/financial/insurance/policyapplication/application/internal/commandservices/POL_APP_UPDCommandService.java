package com.example.financial.insurance.policyapplication.application.internal.commandservices;

import com.example.financial.insurance.common.code.ApiCode;
import com.example.financial.insurance.common.exception.BusinessRuleException;
import com.example.financial.insurance.common.exception.ErrorInputException;
import com.example.financial.insurance.policyapplication.application.internal.PolicyApplicationRuleService;
import com.example.financial.insurance.policyapplication.domain.entity.InsuredPersonEntity;
import com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity;
import com.example.financial.insurance.policyapplication.domain.entity.ProductEntity;
import com.example.financial.insurance.policyapplication.domain.enums.ApplicationStatus;
import com.example.financial.insurance.policyapplication.infrastructure.repository.InsuranceApplicationRepository;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationUpdateReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationUpdateRespDto;
import com.example.financial.insurance.policyapplication.interfaces.transform.InsuranceApplicationConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class POL_APP_UPDCommandService {

    private final InsuranceApplicationRepository insuranceApplicationRepository;
    private final InsuranceApplicationConverter insuranceApplicationConverter;
    private final PolicyApplicationRuleService policyApplicationRuleService;

    @Transactional
    public InsuranceApplicationUpdateRespDto updateApplication(String applicationId, InsuranceApplicationUpdateReqDto reqDto) {
        PolicyApplicationEntity existingApplication = insuranceApplicationRepository.findApplicationById(applicationId)
                .orElseThrow(() -> new ErrorInputException(ApiCode.APPLICATION_NOT_FOUND.getCode(), ApiCode.APPLICATION_NOT_FOUND.getMessage()));

        InsuredPersonEntity existingInsuredPerson = insuranceApplicationRepository.findInsuredPersonByApplicationId(applicationId)
                .orElseThrow(() -> new ErrorInputException(ApiCode.APPLICATION_NOT_FOUND.getCode(), ApiCode.APPLICATION_NOT_FOUND.getMessage()));

        validateUpdatable(existingApplication);

        ProductEntity productEntity = insuranceApplicationRepository.findProductByCode(reqDto.getProductCode())
                .orElseThrow(() -> new ErrorInputException(ApiCode.PRODUCT_NOT_FOUND.getCode(), ApiCode.PRODUCT_NOT_FOUND.getMessage()));

        policyApplicationRuleService.validateApplicantAge(reqDto.getApplicantBirthdate());
        policyApplicationRuleService.validateInsuredAge(reqDto.getInsuredBirthdate(), productEntity);
        policyApplicationRuleService.validateRelationship(reqDto.getApplicantIdNo(), reqDto.getInsuredIdNo(), reqDto.getRelationshipToInsured());
        policyApplicationRuleService.validateSumInsured(reqDto.getSumInsured(), productEntity);
        policyApplicationRuleService.validateAnnualPremium(reqDto.getAnnualPremium(), reqDto.getSumInsured());

        if (insuranceApplicationRepository.existsPendingApplicationExcluding(
                applicationId,
                reqDto.getApplicantIdNo(),
                reqDto.getInsuredIdNo(),
                reqDto.getProductCode()
        )) {
            throw new BusinessRuleException(ApiCode.DUPLICATE_PENDING_APPLICATION.getCode(), ApiCode.DUPLICATE_PENDING_APPLICATION.getMessage());
        }

        LocalDateTime updatedTime = LocalDateTime.now();
        PolicyApplicationEntity updatedApplication = insuranceApplicationConverter.toUpdatedPolicyApplicationEntity(existingApplication, reqDto);
        InsuredPersonEntity updatedInsuredPerson = insuranceApplicationConverter.toUpdatedInsuredPersonEntity(existingInsuredPerson, reqDto);

        int applicationRows = insuranceApplicationRepository.updateApplication(updatedApplication);
        int insuredRows = insuranceApplicationRepository.updateInsuredPerson(updatedInsuredPerson);

        if (applicationRows == 0 || insuredRows == 0) {
            throw new BusinessRuleException(ApiCode.APPLICATION_UPDATE_NOT_ALLOWED.getCode(), ApiCode.APPLICATION_UPDATE_NOT_ALLOWED.getMessage());
        }

        return insuranceApplicationConverter.toUpdateRespDto(updatedApplication, reqDto, updatedTime);
    }

    private void validateUpdatable(PolicyApplicationEntity existingApplication) {
        if (existingApplication.getApplicationStatus() != ApplicationStatus.PENDING) {
            throw new BusinessRuleException(ApiCode.APPLICATION_UPDATE_NOT_ALLOWED.getCode(), ApiCode.APPLICATION_UPDATE_NOT_ALLOWED.getMessage());
        }
    }
}