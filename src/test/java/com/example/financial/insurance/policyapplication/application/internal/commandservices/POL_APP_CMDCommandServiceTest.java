package com.example.financial.insurance.policyapplication.application.internal.commandservices;

import com.example.financial.insurance.common.exception.BusinessRuleException;
import com.example.financial.insurance.common.exception.ErrorInputException;
import com.example.financial.insurance.policyapplication.application.internal.PolicyApplicationRuleService;
import com.example.financial.insurance.policyapplication.domain.entity.ProductEntity;
import com.example.financial.insurance.policyapplication.domain.enums.Gender;
import com.example.financial.insurance.policyapplication.domain.enums.RelationshipToInsured;
import com.example.financial.insurance.policyapplication.infrastructure.repository.InsuranceApplicationRepository;
import com.example.financial.insurance.policyapplication.interfaces.dto.InsuranceApplicationCommandReqDto;
import com.example.financial.insurance.policyapplication.interfaces.transform.InsuranceApplicationConverter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class POL_APP_CMDCommandServiceTest {

    @Mock
    private InsuranceApplicationRepository insuranceApplicationRepository;

    private final InsuranceApplicationConverter insuranceApplicationConverter = new InsuranceApplicationConverter();
    private final PolicyApplicationRuleService policyApplicationRuleService = new PolicyApplicationRuleService();

    @InjectMocks
    private POL_APP_CMDCommandService commandService;

    @Test
    void shouldCreateApplicationSuccessfully() {
        InsuranceApplicationCommandReqDto reqDto = buildValidRequest();
        ProductEntity productEntity = buildProduct();

        when(insuranceApplicationRepository.findProductByCode("LIFE001")).thenReturn(Optional.of(productEntity));
        when(insuranceApplicationRepository.existsPendingApplication("A123456789", "A123456789", "LIFE001"))
                .thenReturn(false);
        doNothing().when(insuranceApplicationRepository).save(any(), any());

        commandService = new POL_APP_CMDCommandService(insuranceApplicationRepository, insuranceApplicationConverter, policyApplicationRuleService);

        var response = commandService.createApplication(reqDto);

        assertThat(response.getApplicationId()).startsWith("APP");
        assertThat(response.getApplicationStatus()).isEqualTo("PENDING");
        assertThat(response.getProductCode()).isEqualTo("LIFE001");
    }

    @Test
    void shouldRejectWhenProductDoesNotExist() {
        when(insuranceApplicationRepository.findProductByCode("LIFE001")).thenReturn(Optional.empty());
        commandService = new POL_APP_CMDCommandService(insuranceApplicationRepository, insuranceApplicationConverter, policyApplicationRuleService);

        assertThatThrownBy(() -> commandService.createApplication(buildValidRequest()))
                .isInstanceOf(ErrorInputException.class)
            .hasMessage("Product does not exist");
    }

    @Test
    void shouldRejectWhenAnnualPremiumExceedsRule() {
        InsuranceApplicationCommandReqDto reqDto = InsuranceApplicationCommandReqDto.builder()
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
                .annualPremium(new BigDecimal("30000.00"))
                .contactPhone("0912345678")
                .createdBy("tester")
                .build();

        when(insuranceApplicationRepository.findProductByCode("LIFE001")).thenReturn(Optional.of(buildProduct()));
        commandService = new POL_APP_CMDCommandService(insuranceApplicationRepository, insuranceApplicationConverter, policyApplicationRuleService);

        assertThatThrownBy(() -> commandService.createApplication(reqDto))
                .isInstanceOf(BusinessRuleException.class)
            .hasMessage("Annual premium exceeds 5 percent of sum insured");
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

    private ProductEntity buildProduct() {
        return ProductEntity.builder()
                .code("LIFE001")
                .name("樂活終身壽險")
                .minInsuredAge(18)
                .maxInsuredAge(65)
                .minSumInsured(new BigDecimal("300000.00"))
                .maxSumInsured(new BigDecimal("5000000.00"))
                .build();
    }
}