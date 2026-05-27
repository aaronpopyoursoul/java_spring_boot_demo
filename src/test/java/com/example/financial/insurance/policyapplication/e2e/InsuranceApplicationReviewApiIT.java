package com.example.financial.insurance.policyapplication.e2e;

import com.example.financial.insurance.FinancialInsuranceApplication;
import com.example.financial.insurance.common.ReturnMsg;
import com.example.financial.insurance.policyapplication.domain.enums.ApplicationStatus;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationReviewCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationReviewCommandRespDto;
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
class InsuranceApplicationReviewApiIT extends AbstractMySqlContainerIT {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Test
    void shouldReviewApplicationThroughApi() {
        InsuranceApplicationCommandReqDto createReq = InsuranceApplicationCommandReqDto.builder()
                .applicantIdNo("D123456789")
                .applicantName("黃士豪")
                .applicantGender(Gender.MALE)
                .applicantBirthdate(LocalDate.of(1986, 2, 10))
                .relationshipToInsured(RelationshipToInsured.SELF)
                .insuredIdNo("D123456789")
                .insuredName("黃士豪")
                .insuredGender(Gender.MALE)
                .insuredBirthdate(LocalDate.of(1986, 2, 10))
                .productCode("LIFE001")
                .sumInsured(new BigDecimal("500000.00"))
                .annualPremium(new BigDecimal("20000.00"))
                .contactPhone("0911000222")
                .createdBy("review-api-test")
                .build();

        HttpHeaders applicantHeaders = applicantHeaders(testRestTemplate);
        HttpHeaders reviewerHeaders = reviewerHeaders(testRestTemplate);

        ResponseEntity<ReturnMsg<com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandRespDto>> createResponse = testRestTemplate.exchange(
                "/api/v1/insurance/policy-applications",
                HttpMethod.POST,
                new HttpEntity<>(createReq, applicantHeaders),
                new ParameterizedTypeReference<>() {
                }
        );

        String applicationId = createResponse.getBody().getData().getApplicationId();

        InsuranceApplicationReviewCommandReqDto reviewReq = InsuranceApplicationReviewCommandReqDto.builder()
                .applicationId(applicationId)
                .targetStatus(ApplicationStatus.APPROVED)
                .reviewedBy("underwriter-api")
                .documentsConfirmed(true)
                .build();

        ResponseEntity<ReturnMsg<InsuranceApplicationReviewCommandRespDto>> response = testRestTemplate.exchange(
                "/api/v1/insurance/policy-applications/review",
                HttpMethod.POST,
                new HttpEntity<>(reviewReq, reviewerHeaders),
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("INS-0000");
        assertThat(response.getBody().getData().getCurrentStatus()).isEqualTo("APPROVED");
        assertThat(response.getBody().getData().getReviewedBy()).isEqualTo("reviewer01");
        assertThat(response.getBody().getData().getDocumentsConfirmed()).isTrue();
    }
}