package com.example.financial.insurance.policyapplication.interfaces.rest;

import com.example.financial.insurance.common.exception.GlobalExceptionHandler;
import com.example.financial.insurance.policyapplication.application.internal.PolicyApplicationRuleService;
import com.example.financial.insurance.policyapplication.application.internal.commandservices.POL_APP_CMDCommandService;
import com.example.financial.insurance.policyapplication.domain.entity.InsuredPersonEntity;
import com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity;
import com.example.financial.insurance.policyapplication.domain.entity.ProductEntity;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.policyapplication.infrastructure.repository.InsuranceApplicationRepository;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandRespDto;
import com.example.financial.insurance.policyapplication.interfaces.transform.InsuranceApplicationConverter;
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
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class POL_APP_CMDControllerTest {

        private MockMvc mockMvc;
        private ObjectMapper objectMapper;

        @BeforeEach
        void setUp() {
                objectMapper = new ObjectMapper();
                objectMapper.registerModule(new JavaTimeModule());

                POL_APP_CMDCommandService commandService = new StubCommandService();
                POL_APP_CMDController controller = new POL_APP_CMDController(commandService);

                LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
                validator.afterPropertiesSet();

                mockMvc = MockMvcBuilders.standaloneSetup(controller)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .setValidator(validator)
                                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                                .build();
        }

        @Test
        void shouldReturnSuccessResponse() throws Exception {
                InsuranceApplicationCommandReqDto reqDto = buildValidRequest();

                mockMvc.perform(post("/api/v1/insurance/policy-applications")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(objectMapper.writeValueAsString(reqDto)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.CODE").value("INS-0000"))
                                .andExpect(jsonPath("$.SUCCESS").value(true))
                                .andExpect(jsonPath("$.DATA.APPLICATION_STATUS").value("PENDING"));
        }

        @Test
        void shouldReturnBadRequestWhenValidationFails() throws Exception {
                InsuranceApplicationCommandReqDto reqDto = InsuranceApplicationCommandReqDto.builder()
                                .applicantName("王大明")
                                .build();

                mockMvc.perform(post("/api/v1/insurance/policy-applications")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(objectMapper.writeValueAsString(reqDto)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.CODE").value("INS-COM-4000"));
        }

        private InsuranceApplicationCommandReqDto buildValidRequest() {
                return InsuranceApplicationCommandReqDto.builder()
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
        }

        private static class StubCommandService extends POL_APP_CMDCommandService {

                StubCommandService() {
                        super(new StubRepository(), new InsuranceApplicationConverter(), new PolicyApplicationRuleService());
                }

                @Override
                public InsuranceApplicationCommandRespDto createApplication(InsuranceApplicationCommandReqDto reqDto, String createdBy) {
                        return InsuranceApplicationCommandRespDto.builder()
                                        .applicationId("APP123456789012")
                                        .applicationStatus("PENDING")
                                        .submissionTime(LocalDateTime.of(2026, 5, 26, 10, 30, 0))
                                        .applicantIdNo(reqDto.getApplicantIdNo())
                                        .insuredIdNo(reqDto.getInsuredIdNo())
                                        .productCode(reqDto.getProductCode())
                                        .sumInsured(reqDto.getSumInsured())
                                        .annualPremium(reqDto.getAnnualPremium())
                                        .build();
                }
        }

        private static class StubRepository implements InsuranceApplicationRepository {

                @Override
                public Optional<ProductEntity> findProductByCode(String productCode) {
                        return Optional.empty();
                }

                @Override
                public boolean existsPendingApplication(String applicantIdNo, String insuredIdNo, String productCode) {
                        return false;
                }

                @Override
                public void save(PolicyApplicationEntity policyApplicationEntity, InsuredPersonEntity insuredPersonEntity) {
                }

                @Override
                public Optional<PolicyApplicationEntity> findApplicationById(String applicationId) {
                        return Optional.empty();
                }

                @Override
                public int updateApplicationReview(PolicyApplicationEntity policyApplicationEntity) {
                        return 0;
                }

                @Override
                public long countApplications(
                                String applicationId,
                                String applicantIdNo,
                                String insuredIdNo,
                                String applicationStatus,
                                String productCode,
                                LocalDateTime submissionStartTime,
                                LocalDateTime submissionEndTime
                ) {
                        return 0;
                }

                @Override
                public java.util.List<java.util.Map<String, Object>> findApplications(
                                String applicationId,
                                String applicantIdNo,
                                String insuredIdNo,
                                String applicationStatus,
                                String productCode,
                                LocalDateTime submissionStartTime,
                                LocalDateTime submissionEndTime,
                                Integer offset,
                                Integer pageSize,
                                String sortDirection
                ) {
                        return java.util.List.of();
                }
        }
}