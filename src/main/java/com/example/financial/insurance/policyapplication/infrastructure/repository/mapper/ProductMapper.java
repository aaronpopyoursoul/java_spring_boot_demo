package com.example.financial.insurance.policyapplication.infrastructure.repository.mapper;

import com.example.financial.insurance.policyapplication.domain.entity.ProductEntity;

import java.util.List;

public interface ProductMapper {

    ProductEntity findByCode(String productCode);

    List<ProductEntity> findAll();
}