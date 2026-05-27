package com.example.financial.insurance.policyapplication.application.internal.queryservices;

import com.example.financial.insurance.common.PageResult;
import com.example.financial.insurance.common.exception.ErrorInputException;
import com.example.financial.insurance.policyapplication.domain.entity.InsuredPersonEntity;
import com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity;
import com.example.financial.insurance.policyapplication.domain.entity.ProductEntity;
import com.example.financial.insurance.policyapplication.infrastructure.repository.InsuranceApplicationRepository;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationQueryReqDto;
import com.example.financial.insurance.policyapplication.interfaces.transform.InsuranceApplicationConverter;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class POL_APP_QRYQueryServiceTest {

    private final POL_APP_QRYQueryService queryService = new POL_APP_QRYQueryService(
            new StubRepository(),
            new InsuranceApplicationConverter()
    );

    @Test
    void shouldQueryApplicationsSuccessfully() {
        InsuranceApplicationQueryReqDto reqDto = InsuranceApplicationQueryReqDto.builder()
                .applicantIdNo("A123456789")
            .pageNo(1)
            .pageSize(5)
                .build();

        PageResult<?> result = queryService.queryApplications(reqDto);

        assertThat(result.getTotalCount()).isEqualTo(1L);
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0)).extracting("applicantIdNo", "productCode")
            .containsExactly("A123456789", "LIFE001");
    }

    @Test
    void shouldRejectWhenNoQueryConditionProvided() {
        InsuranceApplicationQueryReqDto reqDto = InsuranceApplicationQueryReqDto.builder().build();

        assertThatThrownBy(() -> queryService.queryApplications(reqDto))
                .isInstanceOf(ErrorInputException.class)
            .hasMessage("At least one query condition is required");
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
        public long countApplications(String applicationId, String applicantIdNo, String insuredIdNo, String applicationStatus, String productCode, LocalDateTime submissionStartTime, LocalDateTime submissionEndTime) {
            return 1L;
        }

        @Override
        public List<Map<String, Object>> findApplications(String applicationId, String applicantIdNo, String insuredIdNo, String applicationStatus, String productCode, LocalDateTime submissionStartTime, LocalDateTime submissionEndTime, Integer offset, Integer pageSize, String sortDirection) {
                return List.of(Map.ofEntries(
                    Map.entry("applicationId", "APPQRY000001"),
                    Map.entry("applicantIdNo", "A123456789"),
                    Map.entry("applicantName", "王大明"),
                    Map.entry("insuredIdNo", "A123456789"),
                    Map.entry("insuredName", "王大明"),
                    Map.entry("productCode", "LIFE001"),
                    Map.entry("productName", "樂活終身壽險"),
                    Map.entry("applicationStatus", "PENDING"),
                    Map.entry("relationshipToInsured", "SELF"),
                    Map.entry("sumInsured", new BigDecimal("500000.00")),
                    Map.entry("annualPremium", new BigDecimal("20000.00")),
                    Map.entry("submissionTime", LocalDateTime.of(2026, 5, 26, 11, 0, 0)),
                    Map.entry("createdBy", "tester")
                ));
        }
    }
}