package com.platform.tmf620.mapper;

import com.platform.tmf620.generated.model.CategoryRefFVO;
import com.platform.tmf620.generated.model.CategoryRefMVO;
import com.platform.tmf620.generated.model.ProductOfferingFVO;
import com.platform.tmf620.generated.model.ProductOfferingMVO;
import com.platform.tmf620.model.ProductOfferingEntity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProductOfferingMapperTest {

    private final ProductOfferingMapper mapper = new ProductOfferingMapper();

    // --- toApiModel ---

    @Test
    void toApiModel_mapsAllFields() {
        ProductOfferingEntity entity = ProductOfferingEntity.builder()
                .id("test-id")
                .name("Xbox Game Pass")
                .description("Gaming subscription")
                .lifecycleStatus("Active")
                .type("ProductOffering")
                .baseType("ProductOffering")
                .build();

        var result = mapper.toApiModel(entity);

        assertThat(result.getId()).isEqualTo("test-id");
        assertThat(result.getName()).isEqualTo("Xbox Game Pass");
        assertThat(result.getDescription()).isEqualTo("Gaming subscription");
        assertThat(result.getLifecycleStatus()).isEqualTo("Active");
        assertThat(result.getAtType()).isEqualTo("ProductOffering");
        assertThat(result.getAtBaseType()).isEqualTo("ProductOffering");
    }

    // --- toEntity ---

    @Test
    void toEntity_withCategory_extractsFirstCategoryName() {
        CategoryRefFVO category = new CategoryRefFVO();
        category.setName("Gaming");

        ProductOfferingFVO fvo = new ProductOfferingFVO();
        fvo.setName("Steam Wallet");
        fvo.setDescription("Steam funds");
        fvo.setLifecycleStatus("Active");
        fvo.setAtType("ProductOffering");
        fvo.setAtBaseType("ProductOffering");
        fvo.setCategory(List.of(category));

        ProductOfferingEntity result = mapper.toEntity(fvo);

        assertThat(result.getName()).isEqualTo("Steam Wallet");
        assertThat(result.getCategory()).isEqualTo("Gaming");
        assertThat(result.getLifecycleStatus()).isEqualTo("Active");
    }

    @Test
    void toEntity_withNullCategory_defaultsToEmptyString() {
        ProductOfferingFVO fvo = new ProductOfferingFVO();
        fvo.setName("Steam Wallet");
        fvo.setCategory(null);

        ProductOfferingEntity result = mapper.toEntity(fvo);

        assertThat(result.getCategory()).isEqualTo("");
    }

    @Test
    void toEntity_withEmptyCategoryList_defaultsToEmptyString() {
        ProductOfferingFVO fvo = new ProductOfferingFVO();
        fvo.setName("Steam Wallet");
        fvo.setCategory(List.of());

        ProductOfferingEntity result = mapper.toEntity(fvo);

        assertThat(result.getCategory()).isEqualTo("");
    }

    @Test
    void toEntity_withNullCategoryName_defaultsToEmptyString() {
        CategoryRefFVO category = new CategoryRefFVO();
        category.setName(null);

        ProductOfferingFVO fvo = new ProductOfferingFVO();
        fvo.setName("Steam Wallet");
        fvo.setCategory(List.of(category));

        ProductOfferingEntity result = mapper.toEntity(fvo);

        assertThat(result.getCategory()).isEqualTo("");
    }

    @Test
    void toEntity_withNullAtBaseType_defaultsToProductOffering() {
        ProductOfferingFVO fvo = new ProductOfferingFVO();
        fvo.setName("Test");
        fvo.setAtBaseType(null);

        ProductOfferingEntity result = mapper.toEntity(fvo);

        assertThat(result.getBaseType()).isEqualTo("ProductOffering");
    }

    // --- partialUpdate ---

    @Test
    void partialUpdate_updatesAllPresentFields() {
        ProductOfferingEntity entity = ProductOfferingEntity.builder()
                .name("Old Name")
                .description("Old Description")
                .lifecycleStatus("Active")
                .type("ProductOffering")
                .baseType("ProductOffering")
                .build();

        CategoryRefMVO category = new CategoryRefMVO();
        category.setName("Entertainment");

        ProductOfferingMVO mvo = new ProductOfferingMVO();
        mvo.setName("New Name");
        mvo.setDescription("New Description");
        mvo.setLifecycleStatus("Inactive");
        mvo.setAtType("ProductOffering");
        mvo.setAtBaseType("ProductOffering");
        mvo.setCategory(List.of(category));

        mapper.partialUpdate(mvo, entity);

        assertThat(entity.getName()).isEqualTo("New Name");
        assertThat(entity.getDescription()).isEqualTo("New Description");
        assertThat(entity.getLifecycleStatus()).isEqualTo("Inactive");
        assertThat(entity.getCategory()).isEqualTo("Entertainment");
    }

    @Test
    void partialUpdate_onlyUpdatesNonNullFields() {
        ProductOfferingEntity entity = ProductOfferingEntity.builder()
                .name("Original Name")
                .description("Original Description")
                .lifecycleStatus("Active")
                .build();

        ProductOfferingMVO mvo = new ProductOfferingMVO();
        mvo.setName(null);
        mvo.setDescription(null);
        mvo.setLifecycleStatus(null);
        mvo.setCategory(null);

        mapper.partialUpdate(mvo, entity);

        // Nothing should have changed
        assertThat(entity.getName()).isEqualTo("Original Name");
        assertThat(entity.getDescription()).isEqualTo("Original Description");
        assertThat(entity.getLifecycleStatus()).isEqualTo("Active");
    }

    @Test
    void partialUpdate_withEmptyCategoryList_doesNotUpdateCategory() {
        ProductOfferingEntity entity = ProductOfferingEntity.builder()
                .category("Gaming")
                .build();

        ProductOfferingMVO mvo = new ProductOfferingMVO();
        mvo.setCategory(List.of());

        mapper.partialUpdate(mvo, entity);

        assertThat(entity.getCategory()).isEqualTo("Gaming");
    }
}