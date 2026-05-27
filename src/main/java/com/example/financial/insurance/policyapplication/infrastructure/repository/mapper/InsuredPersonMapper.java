package com.example.financial.insurance.policyapplication.infrastructure.repository.mapper;

import com.example.financial.insurance.policyapplication.domain.entity.InsuredPersonEntity;

public interface InsuredPersonMapper {

    int insertInsuredPerson(InsuredPersonEntity insuredPersonEntity);

    InsuredPersonEntity selectByApplicationId(String applicationId);

    int updateByApplicationId(InsuredPersonEntity insuredPersonEntity);
}