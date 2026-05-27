package com.example.financial.insurance.policyapplication.interfaces.rest;

import com.example.financial.insurance.policyapplication.domain.entity.ProductEntity;
import com.example.financial.insurance.policyapplication.infrastructure.repository.InsuranceApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class InsuranceWorkbenchControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        InsuranceWorkbenchController controller = new InsuranceWorkbenchController(new StubRepository());
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void shouldRenderWorkbenchPage() throws Exception {
        mockMvc.perform(get("/insurance/workbench"))
                .andExpect(status().isOk())
                .andExpect(view().name("insurance/workbench"))
                .andExpect(model().attributeExists("products"))
                .andExpect(model().attributeExists("quasarAssessment"));
    }

    private static class StubRepository implements InsuranceApplicationRepository {

        @Override
        public java.util.Optional<com.example.financial.insurance.policyapplication.domain.entity.ProductEntity> findProductByCode(String productCode) {
            return java.util.Optional.empty();
        }

        @Override
        public boolean existsPendingApplication(String applicantIdNo, String insuredIdNo, String productCode) {
            return false;
        }

        @Override
        public void save(com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity policyApplicationEntity, com.example.financial.insurance.policyapplication.domain.entity.InsuredPersonEntity insuredPersonEntity) {
        }

        @Override
        public List<ProductEntity> findAllProducts() {
            return List.of(ProductEntity.builder()
                    .code("LIFE001")
                    .name("樂活終身壽險")
                    .minInsuredAge(18)
                    .maxInsuredAge(65)
                    .minSumInsured(new BigDecimal("300000.00"))
                    .maxSumInsured(new BigDecimal("5000000.00"))
                    .build());
        }

        @Override
        public java.util.Optional<com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity> findApplicationById(String applicationId) {
            return java.util.Optional.empty();
        }

        @Override
        public int updateApplicationReview(com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity policyApplicationEntity) {
            return 0;
        }

        @Override
        public long countApplications(String applicationId, String applicantIdNo, String insuredIdNo, String applicationStatus, String productCode, java.time.LocalDateTime submissionStartTime, java.time.LocalDateTime submissionEndTime) {
            return 0;
        }

        @Override
        public List<java.util.Map<String, Object>> findApplications(String applicationId, String applicantIdNo, String insuredIdNo, String applicationStatus, String productCode, java.time.LocalDateTime submissionStartTime, java.time.LocalDateTime submissionEndTime, Integer offset, Integer pageSize, String sortDirection) {
            return List.of();
        }
    }
}