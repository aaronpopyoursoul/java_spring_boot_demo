package com.example.financial.insurance.policyapplication.interfaces.rest;

import com.example.financial.insurance.common.PageResult;
import com.example.financial.insurance.common.exception.ErrorInputException;
import com.example.financial.insurance.common.exception.GlobalExceptionHandler;
import com.example.financial.insurance.policyapplication.application.internal.queryservices.POL_APP_QRYQueryService;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationQueryReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationQueryRespDto;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class POL_APP_QRYControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        POL_APP_QRYController controller = new POL_APP_QRYController(new StubQueryService());
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
            .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void shouldReturnQueryResult() throws Exception {
        InsuranceApplicationQueryReqDto reqDto = InsuranceApplicationQueryReqDto.builder()
                .applicantIdNo("A123456789")
                .build();

        mockMvc.perform(post("/api/v1/insurance/policy-applications/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqDto)))
                .andExpect(status().isOk())
            .andExpect(jsonPath("$.CODE").value("INS-0000"))
            .andExpect(jsonPath("$.SUCCESS").value(true))
            .andExpect(jsonPath("$.DATA.RECORDS[0].APPLICATION_ID").value("APPQRY000001"))
            .andExpect(jsonPath("$.DATA.TOTAL_COUNT").value(1));
    }

    @Test
    void shouldReturnBadRequestWhenNoConditionProvided() throws Exception {
        mockMvc.perform(post("/api/v1/insurance/policy-applications/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.CODE").value("INS-POL-4001"));
    }

    private static class StubQueryService extends POL_APP_QRYQueryService {

        StubQueryService() {
            super(null, null);
        }

        @Override
        public PageResult<InsuranceApplicationQueryRespDto> queryApplications(InsuranceApplicationQueryReqDto reqDto) {
            if (reqDto.getApplicantIdNo() == null || reqDto.getApplicantIdNo().isBlank()) {
                throw new ErrorInputException("INS-POL-4001", "At least one query condition is required");
            }
            return PageResult.<InsuranceApplicationQueryRespDto>builder()
                    .pageNo(1)
                    .pageSize(10)
                    .totalCount(1L)
                    .totalPages(1)
                    .records(List.of(InsuranceApplicationQueryRespDto.builder()
                            .applicationId("APPQRY000001")
                            .applicantIdNo("A123456789")
                            .applicantName("王大明")
                            .insuredIdNo("A123456789")
                            .insuredName("王大明")
                            .productCode("LIFE001")
                            .productName("樂活終身壽險")
                            .applicationStatus("PENDING")
                            .relationshipToInsured("SELF")
                            .sumInsured(new BigDecimal("500000.00"))
                            .annualPremium(new BigDecimal("20000.00"))
                            .submissionTime(LocalDateTime.of(2026, 5, 26, 11, 0, 0))
                            .createdBy("tester")
                            .build()))
                    .build();
        }
    }
}