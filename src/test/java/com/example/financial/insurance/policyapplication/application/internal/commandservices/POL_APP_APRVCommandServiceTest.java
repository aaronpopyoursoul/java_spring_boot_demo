package com.example.financial.insurance.policyapplication.application.internal.commandservices;

import com.example.financial.insurance.common.exception.BusinessRuleException;
import com.example.financial.insurance.common.exception.ErrorInputException;
import com.example.financial.insurance.policyapplication.domain.entity.InsuredPersonEntity;
import com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity;
import com.example.financial.insurance.policyapplication.domain.entity.ProductEntity;
import com.example.financial.insurance.policyapplication.domain.enums.ApplicationStatus;
import com.example.financial.insurance.policyapplication.infrastructure.repository.InsuranceApplicationRepository;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationReviewCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.transform.InsuranceApplicationConverter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class POL_APP_APRVCommandServiceTest {

    @Test
    void shouldApprovePendingApplication() {
        StubRepository stubRepository = new StubRepository();
        POL_APP_APRVCommandService service = new POL_APP_APRVCommandService(stubRepository, new InsuranceApplicationConverter());

        var response = service.reviewApplication(InsuranceApplicationReviewCommandReqDto.builder()
                .applicationId("APP0001")
                .targetStatus(ApplicationStatus.APPROVED)
                .reviewedBy("underwriter")
            .documentsConfirmed(true)
                .build());

        assertThat(response.getApplicationId()).isEqualTo("APP0001");
        assertThat(response.getCurrentStatus()).isEqualTo("APPROVED");
        assertThat(response.getReviewedBy()).isEqualTo("underwriter");
        assertThat(response.getDocumentsConfirmed()).isTrue();
        assertThat(stubRepository.updatedStatus).isEqualTo(ApplicationStatus.APPROVED);
    }

    @Test
    void shouldRejectWhenApplicationDoesNotExist() {
        POL_APP_APRVCommandService service = new POL_APP_APRVCommandService(new EmptyRepository(), new InsuranceApplicationConverter());

        assertThatThrownBy(() -> service.reviewApplication(InsuranceApplicationReviewCommandReqDto.builder()
                .applicationId("APP404")
                .targetStatus(ApplicationStatus.APPROVED)
                .reviewedBy("underwriter")
            .documentsConfirmed(true)
                .build()))
                .isInstanceOf(ErrorInputException.class)
                .hasMessage("Application does not exist");
    }

    @Test
    void shouldRejectWhenRejectionReasonMissing() {
        POL_APP_APRVCommandService service = new POL_APP_APRVCommandService(new StubRepository(), new InsuranceApplicationConverter());

        assertThatThrownBy(() -> service.reviewApplication(InsuranceApplicationReviewCommandReqDto.builder()
                .applicationId("APP0001")
                .targetStatus(ApplicationStatus.REJECTED)
                .reviewedBy("underwriter")
            .documentsConfirmed(true)
                .build()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Rejection reason is required when target status is REJECTED");
    }

    private static class EmptyRepository extends StubRepository {
        @Override
        public Optional<PolicyApplicationEntity> findApplicationById(String applicationId) {
            return Optional.empty();
        }
    }

    private static class StubRepository implements InsuranceApplicationRepository {

        private ApplicationStatus updatedStatus;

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
            return Optional.of(PolicyApplicationEntity.builder()
                    .applicationId(applicationId)
                    .applicationStatus(ApplicationStatus.PENDING)
                    .createdBy("creator")
                    .submissionTime(LocalDateTime.of(2026, 5, 26, 10, 0, 0))
                    .build());
        }

        @Override
        public int updateApplicationReview(PolicyApplicationEntity policyApplicationEntity) {
            this.updatedStatus = policyApplicationEntity.getApplicationStatus();
            return 1;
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