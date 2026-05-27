package com.example.financial.insurance.policyapplication.infrastructure.repository;

import com.example.financial.insurance.FinancialInsuranceApplication;
import com.example.financial.insurance.policyapplication.domain.entity.InsuredPersonEntity;
import com.example.financial.insurance.policyapplication.domain.entity.PolicyApplicationEntity;
import com.example.financial.insurance.policyapplication.domain.enums.ApplicationStatus;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.support.AbstractMySqlContainerIT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = FinancialInsuranceApplication.class)
class InsuranceApplicationRepositoryImplIT extends AbstractMySqlContainerIT {

    @Autowired
    private InsuranceApplicationRepository insuranceApplicationRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldFindProductAndPersistApplication() {
        var product = insuranceApplicationRepository.findProductByCode("LIFE001");
        assertThat(product).isPresent();

        PolicyApplicationEntity policyApplicationEntity = PolicyApplicationEntity.builder()
                .applicationId("APPIT00000001")
                .applicantIdNo("A123456789")
                .applicantName("王大明")
                .applicantGender(Gender.MALE)
                .applicantBirthdate(LocalDate.of(1985, 6, 15))
                .relationshipToInsured(RelationshipToInsured.SELF)
                .insuredIdNo("A123456789")
                .productCode("LIFE001")
                .sumInsured(new BigDecimal("500000.00"))
                .annualPremium(new BigDecimal("20000.00"))
                .applicationStatus(ApplicationStatus.PENDING)
                .submissionTime(LocalDateTime.of(2026, 5, 26, 10, 30, 0))
                .createdBy("integration-test")
                .build();

        InsuredPersonEntity insuredPersonEntity = InsuredPersonEntity.builder()
                .insuredId("INSIT00000001")
                .applicationId("APPIT00000001")
                .insuredIdNo("A123456789")
                .insuredName("王大明")
                .insuredGender(Gender.MALE)
                .insuredBirthdate(LocalDate.of(1985, 6, 15))
                .contactPhone("0912345678")
                .build();

        insuranceApplicationRepository.save(policyApplicationEntity, insuredPersonEntity);

        Integer policyCount = jdbcTemplate.queryForObject(
                "select count(1) from policy_application where application_id = ?",
                Integer.class,
                "APPIT00000001"
        );
        Integer insuredCount = jdbcTemplate.queryForObject(
                "select count(1) from insured_person where application_id = ?",
                Integer.class,
                "APPIT00000001"
        );

        assertThat(policyCount).isEqualTo(1);
        assertThat(insuredCount).isEqualTo(1);
        assertThat(insuranceApplicationRepository.existsPendingApplication("A123456789", "A123456789", "LIFE001"))
                .isTrue();
        assertThat(insuranceApplicationRepository.findAllProducts()).hasSizeGreaterThanOrEqualTo(3);
        assertThat(insuranceApplicationRepository.findInsuredPersonByApplicationId("APPIT00000001")).isPresent();

        var queryResult = insuranceApplicationRepository.findApplications(
                "APPIT00000001",
                null,
                null,
                null,
                null,
                null,
                null,
                0,
                10,
                "DESC"
        );

        long totalCount = insuranceApplicationRepository.countApplications(
                "APPIT00000001",
                null,
                null,
                null,
                null,
                null,
                null
        );

        assertThat(queryResult).hasSize(1);
        assertThat(totalCount).isEqualTo(1L);
        assertThat(queryResult.get(0)).containsEntry("applicationId", "APPIT00000001");
        assertThat(queryResult.get(0)).containsEntry("productCode", "LIFE001");

        PolicyApplicationEntity updateTarget = PolicyApplicationEntity.builder()
                .applicationId("APPIT00000001")
                .applicantIdNo("A123456789")
                .applicantName("王大明")
                .applicantGender(Gender.MALE)
                .applicantBirthdate(LocalDate.of(1985, 6, 15))
                .relationshipToInsured(RelationshipToInsured.SPOUSE)
                .insuredIdNo("B123456789")
                .productCode("LIFE002")
                .sumInsured(new BigDecimal("1200000.00"))
                .annualPremium(new BigDecimal("48000.00"))
                .build();
        InsuredPersonEntity updateInsured = InsuredPersonEntity.builder()
                .applicationId("APPIT00000001")
                .insuredIdNo("B123456789")
                .insuredName("王小美")
                .insuredGender(Gender.FEMALE)
                .insuredBirthdate(LocalDate.of(1986, 8, 12))
                .contactPhone("0933555777")
                .build();

        int updatedApplicationRows = insuranceApplicationRepository.updateApplication(updateTarget);
        int updatedInsuredRows = insuranceApplicationRepository.updateInsuredPerson(updateInsured);

        PolicyApplicationEntity updated = insuranceApplicationRepository.findApplicationById("APPIT00000001").orElseThrow();
        InsuredPersonEntity updatedInsuredPerson = insuranceApplicationRepository.findInsuredPersonByApplicationId("APPIT00000001").orElseThrow();

        assertThat(updatedApplicationRows).isEqualTo(1);
        assertThat(updatedInsuredRows).isEqualTo(1);
        assertThat(updated.getProductCode()).isEqualTo("LIFE002");
        assertThat(updated.getRelationshipToInsured()).isEqualTo(RelationshipToInsured.SPOUSE);
        assertThat(updatedInsuredPerson.getContactPhone()).isEqualTo("0933555777");

        PolicyApplicationEntity existing = insuranceApplicationRepository.findApplicationById("APPIT00000001").orElseThrow();
        PolicyApplicationEntity reviewTarget = PolicyApplicationEntity.builder()
                .applicationId(existing.getApplicationId())
                .applicationStatus(ApplicationStatus.APPROVED)
                .reviewTime(LocalDateTime.of(2026, 5, 27, 9, 0, 0))
                .reviewedBy("reviewer")
                .rejectionReason(null)
                .build();

        int updatedRows = insuranceApplicationRepository.updateApplicationReview(reviewTarget);
        PolicyApplicationEntity reviewed = insuranceApplicationRepository.findApplicationById("APPIT00000001").orElseThrow();

        assertThat(updatedRows).isEqualTo(1);
        assertThat(reviewed.getApplicationStatus()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(reviewed.getReviewedBy()).isEqualTo("reviewer");
    }
}