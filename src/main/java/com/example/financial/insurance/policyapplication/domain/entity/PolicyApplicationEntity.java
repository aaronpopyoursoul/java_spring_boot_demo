package com.example.financial.insurance.policyapplication.domain.entity;

import com.example.financial.insurance.policyapplication.domain.enums.ApplicationStatus;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PolicyApplicationEntity {

    private String applicationId;
    private String applicantIdNo;
    private String applicantName;
    private Gender applicantGender;
    private LocalDate applicantBirthdate;
    private RelationshipToInsured relationshipToInsured;
    private String insuredIdNo;
    private String productCode;
    private BigDecimal sumInsured;
    private BigDecimal annualPremium;
    private ApplicationStatus applicationStatus;
    private LocalDateTime submissionTime;
    private LocalDateTime reviewTime;
    private String reviewedBy;
    private String rejectionReason;
    private String createdBy;
}