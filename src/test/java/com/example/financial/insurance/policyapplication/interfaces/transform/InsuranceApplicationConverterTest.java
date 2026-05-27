package com.example.financial.insurance.policyapplication.interfaces.transform;

import com.example.financial.insurance.policyapplication.domain.enums.ApplicationStatus;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandReqDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class InsuranceApplicationConverterTest {

    private final InsuranceApplicationConverter converter = new InsuranceApplicationConverter();

    @Test
    void shouldConvertRequestToEntitiesAndResponse() {
        InsuranceApplicationCommandReqDto reqDto = InsuranceApplicationCommandReqDto.builder()
                .applicantIdNo("A123456789")
                .applicantName("王大明")
                .applicantGender(Gender.MALE)
                .applicantBirthdate(LocalDate.of(1985, 6, 15))
                .relationshipToInsured(RelationshipToInsured.SELF)
                .insuredIdNo("A123456789")
                .insuredName("王大明")
                .insuredGender(Gender.MALE)
                .insuredBirthdate(LocalDate.of(1985, 6, 15))
                .productCode("LIFE001")
                .sumInsured(new BigDecimal("500000.00"))
                .annualPremium(new BigDecimal("20000.00"))
                .contactPhone("0912345678")
                .createdBy("tester")
                .build();

        LocalDateTime submissionTime = LocalDateTime.of(2026, 5, 26, 10, 30, 0);

        var policyEntity = converter.toPolicyApplicationEntity(reqDto, "APP0001", submissionTime);
        var insuredEntity = converter.toInsuredPersonEntity(reqDto, "APP0001", "INS0001");
        var respDto = converter.toCommandRespDto(policyEntity, reqDto.getInsuredBirthdate());

        assertThat(policyEntity.getApplicationId()).isEqualTo("APP0001");
        assertThat(policyEntity.getApplicationStatus()).isEqualTo(ApplicationStatus.PENDING);
        assertThat(insuredEntity.getApplicationId()).isEqualTo("APP0001");
        assertThat(insuredEntity.getInsuredId()).isEqualTo("INS0001");
        assertThat(respDto.getApplicationId()).isEqualTo("APP0001");
        assertThat(respDto.getApplicationStatus()).isEqualTo("PENDING");
        assertThat(respDto.getSubmissionTime()).isEqualTo(submissionTime);
        assertThat(respDto.getRiskLevel()).isEqualTo("MEDIUM");
    }

    @Test
    void shouldConvertQueryResultMapToResponseDto() {
        Map<String, Object> row = Map.ofEntries(
            Map.entry("applicationId", "APP0002"),
            Map.entry("applicantIdNo", "B123456789"),
            Map.entry("applicantName", "林怡君"),
            Map.entry("insuredIdNo", "B123456789"),
            Map.entry("insuredName", "林怡君"),
            Map.entry("productCode", "LIFE001"),
            Map.entry("productName", "樂活終身壽險"),
            Map.entry("applicationStatus", "PENDING"),
            Map.entry("relationshipToInsured", "SELF"),
            Map.entry("sumInsured", new BigDecimal("500000.00")),
            Map.entry("annualPremium", new BigDecimal("20000.00")),
            Map.entry("submissionTime", LocalDateTime.of(2026, 5, 26, 11, 0, 0)),
            Map.entry("createdBy", "tester")
        );

        var result = converter.toQueryRespDtos(List.of(row));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getApplicationId()).isEqualTo("APP0002");
        assertThat(result.get(0).getProductName()).isEqualTo("樂活終身壽險");
    }
}