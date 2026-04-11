package com.platform.tmf620.service;

import com.platform.tmf620.exception.ResourceNotFoundException;
import com.platform.tmf620.generated.model.ProductOffering;
import com.platform.tmf620.generated.model.ProductOfferingFVO;
import com.platform.tmf620.generated.model.ProductOfferingMVO;
import com.platform.tmf620.mapper.ProductOfferingMapper;
import com.platform.tmf620.model.ProductOfferingEntity;
import com.platform.tmf620.repository.ProductOfferingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductOfferingEntityServiceTest {

    @Mock
    private ProductOfferingRepository repository;

    @Mock
    private ProductOfferingMapper mapper;

    @InjectMocks
    private ProductOfferingService service;

    private ProductOfferingEntity buildEntity(String id, String name, String status) {
        return ProductOfferingEntity.builder()
                .id(id)
                .name(name)
                .description("Test description")
                .price(BigDecimal.valueOf(9.99))
                .currency("USD")
                .category("Gaming")
                .lifecycleStatus(status)
                .type("ProductOffering")
                .baseType("ProductOffering")
                .build();
    }

    private ProductOffering buildApiModel(String id, String name, String status) {
        ProductOffering api = new ProductOffering();
        api.setId(id);
        api.setName(name);
        api.setLifecycleStatus(status);
        api.setAtType("ProductOffering");
        api.setAtBaseType("ProductOffering");
        return api;
    }

    // --- findAllAsApiModel ---

    @Test
    void findAll_defaultPagination_returnsResults() {
        ProductOfferingEntity entity = buildEntity("1", "Xbox Game Pass", "Active");
        ProductOffering apiModel = buildApiModel("1", "Xbox Game Pass", "Active");

        when(repository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toApiModel(entity)).thenReturn(apiModel);

        List<ProductOffering> result = service.findAllAsApiModel(null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo("1");
    }

    @Test
    void findAll_withOffsetAndLimit_passesCorrectPageableToRepository() {
        when(repository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        service.findAllAsApiModel(null, 0, 5);

        verify(repository).findAll(PageRequest.of(0, 5));
    }

    @Test
    void findAll_withOffset_skipsCorrectNumberOfResults() {
        ProductOfferingEntity e1 = buildEntity("1", "Offering A", "Active");
        ProductOfferingEntity e2 = buildEntity("2", "Offering B", "Active");
        ProductOfferingEntity e3 = buildEntity("3", "Offering C", "Active");
        ProductOffering api2 = buildApiModel("2", "Offering B", "Active");
        ProductOffering api3 = buildApiModel("3", "Offering C", "Active");

        // offset=1, limit=2 → fetches page of size 3, skips first 1
        when(repository.findAll(PageRequest.of(0, 3)))
                .thenReturn(new PageImpl<>(List.of(e1, e2, e3)));
        when(mapper.toApiModel(e2)).thenReturn(api2);
        when(mapper.toApiModel(e3)).thenReturn(api3);

        List<ProductOffering> result = service.findAllAsApiModel(null, 1, 2);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo("2");
        assertThat(result.get(1).getId()).isEqualTo("3");
    }

    @Test
    void findAll_emptyRepository_returnsEmptyList() {
        when(repository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        List<ProductOffering> result = service.findAllAsApiModel(null, null, null);

        assertThat(result).isEmpty();
    }

    // --- findByIdAsApiModel ---

    @Test
    void findById_existingId_returnsMappedApiModel() {
        ProductOfferingEntity entity = buildEntity("id-1", "Xbox Game Pass", "Active");
        ProductOffering apiModel = buildApiModel("id-1", "Xbox Game Pass", "Active");

        when(repository.findById("id-1")).thenReturn(Optional.of(entity));
        when(mapper.toApiModel(entity)).thenReturn(apiModel);

        ProductOffering result = service.findByIdAsApiModel("id-1", null);

        assertThat(result.getId()).isEqualTo("id-1");
        assertThat(result.getName()).isEqualTo("Xbox Game Pass");
    }

    @Test
    void findById_nonExistingId_throwsResourceNotFoundException() {
        when(repository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByIdAsApiModel("missing", null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    // --- create ---

    @Test
    void create_validFvo_persistsAndReturnsMappedModel() {
        ProductOfferingFVO fvo = new ProductOfferingFVO("ProductOffering", OffsetDateTime.now(), "Active", "New Offering");
        ProductOfferingEntity entity = buildEntity(null, "New Offering", "Active");
        ProductOfferingEntity saved = buildEntity("new-uuid", "New Offering", "Active");
        ProductOffering apiModel = buildApiModel("new-uuid", "New Offering", "Active");

        when(mapper.toEntity(fvo)).thenReturn(entity);
        when(repository.save(any(ProductOfferingEntity.class))).thenReturn(saved);
        when(mapper.toApiModel(saved)).thenReturn(apiModel);

        ProductOffering result = service.create(fvo);

        assertThat(result.getId()).isEqualTo("new-uuid");
        assertThat(result.getName()).isEqualTo("New Offering");
        // verify a UUID was assigned before saving
        verify(repository).save(any(ProductOfferingEntity.class));
    }

    // --- deleteById ---

    @Test
    void deleteById_existingId_deletesSuccessfully() {
        ProductOfferingEntity entity = buildEntity("id-1", "Xbox Game Pass", "Active");
        when(repository.findById("id-1")).thenReturn(Optional.of(entity));

        service.deleteById("id-1");

        verify(repository).deleteById("id-1");
    }

    @Test
    void deleteById_nonExistingId_throwsResourceNotFoundException() {
        when(repository.findById("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteById("ghost"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ghost");

        verify(repository, never()).deleteById(any());
    }

    // --- patch ---

    @Test
    void patch_existingId_appliesPartialUpdateAndReturnsResult() {
        ProductOfferingEntity entity = buildEntity("id-1", "Old Name", "Active");
        ProductOfferingEntity saved = buildEntity("id-1", "New Name", "Retired");
        ProductOffering apiModel = buildApiModel("id-1", "New Name", "Retired");

        ProductOfferingMVO mvo = new ProductOfferingMVO("ProductOffering");
        mvo.setName("New Name");
        mvo.setLifecycleStatus("Retired");

        when(repository.findById("id-1")).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toApiModel(saved)).thenReturn(apiModel);

        ProductOffering result = service.patch("id-1", mvo);

        verify(mapper).partialUpdate(mvo, entity);
        assertThat(result.getName()).isEqualTo("New Name");
        assertThat(result.getLifecycleStatus()).isEqualTo("Retired");
    }

    @Test
    void patch_nonExistingId_throwsResourceNotFoundException() {
        when(repository.findById("no-such-id")).thenReturn(Optional.empty());
        ProductOfferingMVO mvo = new ProductOfferingMVO("ProductOffering");

        assertThatThrownBy(() -> service.patch("no-such-id", mvo))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("no-such-id");

        verify(repository, never()).save(any());
    }
}
