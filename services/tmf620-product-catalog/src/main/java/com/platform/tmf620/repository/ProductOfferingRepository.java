package com.platform.tmf620.repository;

import com.platform.tmf620.model.ProductOfferingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductOfferingRepository extends JpaRepository<ProductOfferingEntity, String> {

    List<ProductOfferingEntity> findByCategory(String category);
    List<ProductOfferingEntity> findByLifecycleStatus(String findByLifecycleStatus);
    List<ProductOfferingEntity> findByCategoryAndLifecycleStatus(String category, String lifecycleStatus);
}