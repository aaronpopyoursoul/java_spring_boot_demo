package com.example.financial.insurance.policyapplication.e2e;

import com.example.financial.insurance.FinancialInsuranceApplication;
import com.example.financial.insurance.common.ReturnMsg;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandRespDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationUpdateReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationUpdateRespDto;
import com.example.financial.insurance.support.AbstractMySqlContainerIT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = FinancialInsuranceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class InsuranceApplicationUpdateApiIT extends AbstractMySqlContainerIT {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Test
    void shouldUpdateApplicationThroughApi() {
        InsuranceApplicationCommandReqDto createReq = InsuranceApplicationCommandReqDto.builder()
                .applicantIdNo("E123456789")
                .applicantName("張雅婷")
                .applicantGender(Gender.FEMALE)
                .applicantBirthdate(LocalDate.of(1989, 9, 14))
                .relationshipToInsured(RelationshipToInsured.SELF)
                .insuredIdNo("E123456789")
                .insuredName("張雅婷")
                .insuredGender(Gender.FEMALE)
                .insuredBirthdate(LocalDate.of(1989, 9, 14))
                .productCode("LIFE001")
                .sumInsured(new BigDecimal("500000.00"))
                .annualPremium(new BigDecimal("20000.00"))
                .contactPhone("0911222333")
                .createdBy("update-api-test")
                .build();

        HttpHeaders headers = applicantHeaders(testRestTemplate);

        ResponseEntity<ReturnMsg<InsuranceApplicationCommandRespDto>> createResponse = testRestTemplate.exchange(
                "/api/v1/insurance/policy-applications",
                HttpMethod.POST,
                new HttpEntity<>(createReq, headers),
                new ParameterizedTypeReference<>() {
                }
        );

        String applicationId = createResponse.getBody().getData().getApplicationId();

        InsuranceApplicationUpdateReqDto updateReq = InsuranceApplicationUpdateReqDto.builder()
                .applicantIdNo("E123456789")
                .applicantName("張雅婷")
                .applicantGender(Gender.FEMALE)
                .applicantBirthdate(LocalDate.of(1989, 9, 14))
                .relationshipToInsured(RelationshipToInsured.SPOUSE)
                .insuredIdNo("F223456789")
                .insuredName("李志宏")
                .insuredGender(Gender.MALE)
                .insuredBirthdate(LocalDate.of(1980, 3, 18))
                .productCode("LIFE002")
                .sumInsured(new BigDecimal("1800000.00"))
                .annualPremium(new BigDecimal("70000.00"))
                .contactPhone("0933666777")
                .build();

        ResponseEntity<ReturnMsg<InsuranceApplicationUpdateRespDto>> response = testRestTemplate.exchange(
                "/api/v1/insurance/policy-applications/" + applicationId,
                HttpMethod.PUT,
                new HttpEntity<>(updateReq, headers),
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("INS-0000");
        assertThat(response.getBody().getData().getApplicationId()).isEqualTo(applicationId);
        assertThat(response.getBody().getData().getRiskLevel()).isEqualTo("MEDIUM");
        assertThat(response.getBody().getData().getProductCode()).isEqualTo("LIFE002");
    }
}