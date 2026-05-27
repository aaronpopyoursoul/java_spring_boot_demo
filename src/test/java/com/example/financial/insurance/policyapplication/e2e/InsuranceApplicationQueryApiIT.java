package com.example.financial.insurance.policyapplication.e2e;

import com.example.financial.insurance.FinancialInsuranceApplication;
import com.example.financial.insurance.common.PageResult;
import com.example.financial.insurance.common.ReturnMsg;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationQueryReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationQueryRespDto;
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
class InsuranceApplicationQueryApiIT extends AbstractMySqlContainerIT {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Test
    void shouldQueryApplicationThroughApi() {
        InsuranceApplicationCommandReqDto createReq = InsuranceApplicationCommandReqDto.builder()
                .applicantIdNo("C123456789")
                .applicantName("陳美玲")
                .applicantGender(Gender.FEMALE)
                .applicantBirthdate(LocalDate.of(1987, 7, 9))
                .relationshipToInsured(RelationshipToInsured.SELF)
                .insuredIdNo("C123456789")
                .insuredName("陳美玲")
                .insuredGender(Gender.FEMALE)
                .insuredBirthdate(LocalDate.of(1987, 7, 9))
                .productCode("LIFE002")
                .sumInsured(new BigDecimal("800000.00"))
                .annualPremium(new BigDecimal("32000.00"))
                .contactPhone("0933555666")
                .createdBy("query-api-test")
                .build();

        HttpHeaders headers = applicantHeaders(testRestTemplate);

        testRestTemplate.postForEntity(
                "/api/v1/insurance/policy-applications",
                new HttpEntity<>(createReq, headers),
                String.class
        );

        InsuranceApplicationQueryReqDto queryReq = InsuranceApplicationQueryReqDto.builder()
                .applicantIdNo("C123456789")
                .pageNo(1)
                .pageSize(10)
                .sortDirection("DESC")
                .build();

        ResponseEntity<ReturnMsg<PageResult<InsuranceApplicationQueryRespDto>>> response = testRestTemplate.exchange(
                "/api/v1/insurance/policy-applications/query",
                HttpMethod.POST,
                new HttpEntity<>(queryReq, headers),
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("INS-0000");
        assertThat(response.getBody().getSuccess()).isTrue();
        assertThat(response.getBody().getData().getRecords()).isNotEmpty();
        assertThat(response.getBody().getData().getRecords().get(0).getApplicantIdNo()).isEqualTo("C123456789");
    }
}