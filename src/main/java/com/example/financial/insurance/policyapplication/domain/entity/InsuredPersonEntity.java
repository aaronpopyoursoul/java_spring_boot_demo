package com.example.financial.insurance.policyapplication.domain.entity;

import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsuredPersonEntity {

    private String insuredId;
    private String applicationId;
    private String insuredIdNo;
    private String insuredName;
    private Gender insuredGender;
    private LocalDate insuredBirthdate;
    private String contactPhone;
}