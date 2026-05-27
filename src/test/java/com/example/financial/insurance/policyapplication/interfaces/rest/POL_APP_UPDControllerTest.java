package com.example.financial.insurance.policyapplication.interfaces.rest;

import com.example.financial.insurance.common.exception.GlobalExceptionHandler;
import com.example.financial.insurance.policyapplication.application.internal.commandservices.POL_APP_UPDCommandService;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationUpdateReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationUpdateRespDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class POL_APP_UPDControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        POL_APP_UPDController controller = new POL_APP_UPDController(new StubUpdateService());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void shouldReturnUpdateResult() throws Exception {
        mockMvc.perform(put("/api/v1/insurance/policy-applications/APP0001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.CODE").value("INS-0000"))
                .andExpect(jsonPath("$.DATA.APPLICATION_ID").value("APP0001"))
                .andExpect(jsonPath("$.DATA.RISK_LEVEL").value("MEDIUM"));
    }

    private InsuranceApplicationUpdateReqDto buildRequest() {
        return InsuranceApplicationUpdateReqDto.builder()
                .applicantIdNo("A123456789")
                .applicantName("王大明")
                .applicantGender(Gender.MALE)
                .applicantBirthdate(LocalDate.of(1985, 6, 15))
                .relationshipToInsured(RelationshipToInsured.SPOUSE)
                .insuredIdNo("B123456789")
                .insuredName("王小美")
                .insuredGender(Gender.FEMALE)
                .insuredBirthdate(LocalDate.of(1978, 4, 8))
                .productCode("LIFE002")
                .sumInsured(new BigDecimal("1800000.00"))
                .annualPremium(new BigDecimal("70000.00"))
                .contactPhone("0933555777")
                .build();
    }

    private static class StubUpdateService extends POL_APP_UPDCommandService {

        StubUpdateService() {
            super(null, null, null);
        }

        @Override
        public InsuranceApplicationUpdateRespDto updateApplication(String applicationId, InsuranceApplicationUpdateReqDto reqDto) {
            return InsuranceApplicationUpdateRespDto.builder()
                    .applicationId(applicationId)
                    .applicationStatus("PENDING")
                    .updatedTime(LocalDateTime.of(2026, 5, 27, 10, 30, 0))
                    .productCode(reqDto.getProductCode())
                    .sumInsured(reqDto.getSumInsured())
                    .annualPremium(reqDto.getAnnualPremium())
                    .premiumRatio(new BigDecimal("0.0389"))
                    .riskLevel("MEDIUM")
                    .build();
        }
    }
}