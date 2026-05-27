package com.example.financial.insurance.policyapplication.application.internal.commandservices;

import com.example.financial.insurance.common.exception.BusinessRuleException;
import com.example.financial.insurance.policyapplication.application.internal.PolicyApplicationRuleService;
import com.example.financial.insurance.policyapplication.domain.entity.InsuredPersonEntity;
import com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity;
import com.example.financial.insurance.policyapplication.domain.entity.ProductEntity;
import com.example.financial.insurance.policyapplication.domain.enums.ApplicationStatus;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.policyapplication.infrastructure.repository.InsuranceApplicationRepository;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationUpdateReqDto;
import com.example.financial.insurance.policyapplication.interfaces.transform.InsuranceApplicationConverter;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class POL_APP_UPDCommandServiceTest {

    @Test
    void shouldUpdatePendingApplication() {
        StubRepository repository = new StubRepository();
        POL_APP_UPDCommandService service = new POL_APP_UPDCommandService(
                repository,
                new InsuranceApplicationConverter(),
                new PolicyApplicationRuleService()
        );

        var response = service.updateApplication("APP0001", buildRequest());

        assertThat(response.getApplicationId()).isEqualTo("APP0001");
        assertThat(response.getApplicationStatus()).isEqualTo("PENDING");
        assertThat(response.getRiskLevel()).isEqualTo("MEDIUM");
        assertThat(repository.updatedProductCode).isEqualTo("LIFE002");
        assertThat(repository.updatedPhone).isEqualTo("0933555777");
    }

    @Test
    void shouldRejectNonPendingApplication() {
        StubRepository repository = new StubRepository();
        repository.applicationStatus = ApplicationStatus.APPROVED;
        POL_APP_UPDCommandService service = new POL_APP_UPDCommandService(
                repository,
                new InsuranceApplicationConverter(),
                new PolicyApplicationRuleService()
        );

        assertThatThrownBy(() -> service.updateApplication("APP0001", buildRequest()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Only pending application can be updated");
    }

    private InsuranceApplicationUpdateReqDto buildRequest() {
        return InsuranceApplicationUpdateReqDto.builder()
                .applicantIdNo("A123456789")
                .applicantName("王大明")
                .applicantGender(Gender.MALE)
                .applicantBirthdate(LocalDate.of(1985, 6, 15))
                .relationshipToInsured(RelationshipToInsured.SPOUSE)
                .insuredIdNo("B223456789")
                .insuredName("王小美")
                .insuredGender(Gender.FEMALE)
                .insuredBirthdate(LocalDate.of(1978, 4, 8))
                .productCode("LIFE002")
                .sumInsured(new BigDecimal("1800000.00"))
                .annualPremium(new BigDecimal("70000.00"))
                .contactPhone("0933555777")
                .build();
    }

    private static class StubRepository implements InsuranceApplicationRepository {

        private ApplicationStatus applicationStatus = ApplicationStatus.PENDING;
        private String updatedProductCode;
        private String updatedPhone;

        @Override
        public Optional<ProductEntity> findProductByCode(String productCode) {
            return Optional.of(ProductEntity.builder()
                    .code(productCode)
                    .name("安心定期壽險")
                    .minInsuredAge(20)
                    .maxInsuredAge(70)
                    .minSumInsured(new BigDecimal("500000.00"))
                    .maxSumInsured(new BigDecimal("10000000.00"))
                    .build());
        }

        @Override
        public boolean existsPendingApplication(String applicantIdNo, String insuredIdNo, String productCode) {
            return false;
        }

        @Override
        public void save(PolicyApplicationEntity policyApplicationEntity, InsuredPersonEntity insuredPersonEntity) {
        }

        @Override
        public Optional<InsuredPersonEntity> findInsuredPersonByApplicationId(String applicationId) {
            return Optional.of(InsuredPersonEntity.builder()
                    .insuredId("INS0001")
                    .applicationId(applicationId)
                    .insuredIdNo("A123456789")
                    .insuredName("王大明")
                    .insuredGender(Gender.MALE)
                    .insuredBirthdate(LocalDate.of(1985, 6, 15))
                    .contactPhone("0912345678")
                    .build());
        }

        @Override
        public Optional<PolicyApplicationEntity> findApplicationById(String applicationId) {
            return Optional.of(PolicyApplicationEntity.builder()
                    .applicationId(applicationId)
                    .applicantIdNo("A123456789")
                    .applicantName("王大明")
                    .applicantGender(Gender.MALE)
                    .applicantBirthdate(LocalDate.of(1985, 6, 15))
                    .relationshipToInsured(RelationshipToInsured.SELF)
                    .insuredIdNo("A123456789")
                    .productCode("LIFE001")
                    .sumInsured(new BigDecimal("500000.00"))
                    .annualPremium(new BigDecimal("20000.00"))
                    .applicationStatus(applicationStatus)
                    .submissionTime(LocalDateTime.of(2026, 5, 27, 9, 0, 0))
                    .createdBy("creator")
                    .build());
        }

        @Override
        public int updateApplication(PolicyApplicationEntity policyApplicationEntity) {
            this.updatedProductCode = policyApplicationEntity.getProductCode();
            return 1;
        }

        @Override
        public int updateInsuredPerson(InsuredPersonEntity insuredPersonEntity) {
            this.updatedPhone = insuredPersonEntity.getContactPhone();
            return 1;
        }

        @Override
        public int updateApplicationReview(PolicyApplicationEntity policyApplicationEntity) {
            return 0;
        }

        @Override
        public long countApplications(String applicationId, String applicantIdNo, String insuredIdNo, String applicationStatus, String productCode, LocalDateTime submissionStartTime, LocalDateTime submissionEndTime) {
            return 0;
        }

        @Override
        public List<Map<String, Object>> findApplications(String applicationId, String applicantIdNo, String insuredIdNo, String applicationStatus, String productCode, LocalDateTime submissionStartTime, LocalDateTime submissionEndTime, Integer offset, Integer pageSize, String sortDirection) {
            return List.of();
        }
    }
}