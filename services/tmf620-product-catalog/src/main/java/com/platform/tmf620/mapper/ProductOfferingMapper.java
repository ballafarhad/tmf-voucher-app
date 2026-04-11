package com.platform.tmf620.mapper;

import com.platform.tmf620.generated.model.CategoryRefFVO;
import com.platform.tmf620.generated.model.CategoryRefMVO;
import com.platform.tmf620.generated.model.ProductOffering;
import com.platform.tmf620.generated.model.ProductOfferingFVO;
import com.platform.tmf620.generated.model.ProductOfferingMVO;
import com.platform.tmf620.model.ProductOfferingEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ProductOfferingMapper {

    public ProductOffering toApiModel(ProductOfferingEntity entity) {
        ProductOffering api = new ProductOffering();
        api.setId(entity.getId());
        api.setName(entity.getName());
        api.setDescription(entity.getDescription());
        api.setLifecycleStatus(entity.getLifecycleStatus());
        api.setAtType(entity.getType());
        api.setAtBaseType(entity.getBaseType());
        return api;
    }

    public ProductOfferingEntity toEntity(ProductOfferingFVO fvo) {
        List<CategoryRefFVO> categories = fvo.getCategory();
        String categoryName = "";
        if (categories != null && !categories.isEmpty()) {
            String name = categories.get(0).getName();
            if (name != null) {
                categoryName = name;
            }
        }

        return ProductOfferingEntity.builder()
                .name(fvo.getName())
                .description(fvo.getDescription())
                .price(BigDecimal.ZERO)
                .currency("USD")
                .category(categoryName)
                .lifecycleStatus(fvo.getLifecycleStatus())
                .type(fvo.getAtType())
                .baseType(fvo.getAtBaseType() != null ? fvo.getAtBaseType() : "ProductOffering")
                .build();
    }

    public void partialUpdate(ProductOfferingMVO mvo, ProductOfferingEntity entity) {
        if (mvo.getName() != null) {
            entity.setName(mvo.getName());
        }
        if (mvo.getDescription() != null) {
            entity.setDescription(mvo.getDescription());
        }
        if (mvo.getLifecycleStatus() != null) {
            entity.setLifecycleStatus(mvo.getLifecycleStatus());
        }
        if (mvo.getAtType() != null) {
            entity.setType(mvo.getAtType());
        }
        if (mvo.getAtBaseType() != null) {
            entity.setBaseType(mvo.getAtBaseType());
        }
        List<CategoryRefMVO> categories = mvo.getCategory();
        if (categories != null && !categories.isEmpty()) {
            String name = categories.get(0).getName();
            if (name != null) {
                entity.setCategory(name);
            }
        }
    }
}
