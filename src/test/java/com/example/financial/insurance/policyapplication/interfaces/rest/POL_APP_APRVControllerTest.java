package com.example.financial.insurance.policyapplication.interfaces.rest;

import com.example.financial.insurance.common.exception.GlobalExceptionHandler;
import com.example.financial.insurance.policyapplication.application.internal.commandservices.POL_APP_APRVCommandService;
import com.example.financial.insurance.policyapplication.domain.enums.ApplicationStatus;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationReviewCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationReviewCommandRespDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class POL_APP_APRVControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        POL_APP_APRVController controller = new POL_APP_APRVController(new StubApprovalService());
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void shouldReturnApprovalResult() throws Exception {
        InsuranceApplicationReviewCommandReqDto reqDto = InsuranceApplicationReviewCommandReqDto.builder()
                .applicationId("APP0001")
                .targetStatus(ApplicationStatus.APPROVED)
                .reviewedBy("underwriter")
            .documentsConfirmed(true)
                .build();

        mockMvc.perform(post("/api/v1/insurance/policy-applications/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.CODE").value("INS-0000"))
                .andExpect(jsonPath("$.DATA.CURRENT_STATUS").value("APPROVED"));
    }

    @Test
    void shouldReturnBadRequestWhenApplicationIdMissing() throws Exception {
        mockMvc.perform(post("/api/v1/insurance/policy-applications/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.CODE").value("INS-COM-4000"));
    }

    private static class StubApprovalService extends POL_APP_APRVCommandService {

        StubApprovalService() {
            super(null, null);
        }

        @Override
        public InsuranceApplicationReviewCommandRespDto reviewApplication(InsuranceApplicationReviewCommandReqDto reqDto, String reviewedBy) {
            return InsuranceApplicationReviewCommandRespDto.builder()
                    .applicationId(reqDto.getApplicationId())
                    .previousStatus("PENDING")
                    .currentStatus(reqDto.getTargetStatus().name())
                .reviewedBy(reviewedBy)
                    .reviewTime(LocalDateTime.of(2026, 5, 27, 9, 0, 0))
                    .rejectionReason(reqDto.getRejectionReason())
                    .documentsConfirmed(reqDto.getDocumentsConfirmed())
                    .build();
        }
    }
}