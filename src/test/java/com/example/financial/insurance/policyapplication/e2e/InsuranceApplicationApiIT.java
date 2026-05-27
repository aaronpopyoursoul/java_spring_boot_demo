package com.example.financial.insurance.policyapplication.e2e;

import com.example.financial.insurance.FinancialInsuranceApplication;
import com.example.financial.insurance.common.ReturnMsg;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandRespDto;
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
class InsuranceApplicationApiIT extends AbstractMySqlContainerIT {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Test
    void shouldCreateApplicationThroughApi() {
        InsuranceApplicationCommandReqDto reqDto = InsuranceApplicationCommandReqDto.builder()
                .applicantIdNo("B123456789")
                .applicantName("林怡君")
                .applicantGender(Gender.FEMALE)
                .applicantBirthdate(LocalDate.of(1988, 4, 6))
                .relationshipToInsured(RelationshipToInsured.SELF)
                .insuredIdNo("B123456789")
                .insuredName("林怡君")
                .insuredGender(Gender.FEMALE)
                .insuredBirthdate(LocalDate.of(1988, 4, 6))
                .productCode("LIFE001")
                .sumInsured(new BigDecimal("500000.00"))
                .annualPremium(new BigDecimal("20000.00"))
                .contactPhone("0922333444")
                .createdBy("api-test")
                .build();

            HttpHeaders headers = applicantHeaders(testRestTemplate);

        ResponseEntity<ReturnMsg<InsuranceApplicationCommandRespDto>> response = testRestTemplate.exchange(
                "/api/v1/insurance/policy-applications",
                HttpMethod.POST,
                new HttpEntity<>(reqDto, headers),
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("INS-0000");
        assertThat(response.getBody().getSuccess()).isTrue();
        assertThat(response.getBody().getData().getApplicationStatus()).isEqualTo("PENDING");
    }
}