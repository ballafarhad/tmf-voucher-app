package com.platform.tmf620.service;

import com.platform.tmf620.exception.ResourceNotFoundException;
import com.platform.tmf620.generated.model.ProductOffering;
import com.platform.tmf620.generated.model.ProductOfferingFVO;
import com.platform.tmf620.generated.model.ProductOfferingMVO;
import com.platform.tmf620.mapper.ProductOfferingMapper;
import com.platform.tmf620.model.ProductOfferingEntity;
import com.platform.tmf620.repository.ProductOfferingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductOfferingService {

    private static final int DEFAULT_OFFSET = 0;
    private static final int DEFAULT_LIMIT = 20;

    private final ProductOfferingRepository repository;
    private final ProductOfferingMapper mapper;

    public List<ProductOffering> findAllAsApiModel(String fields, Integer offset, Integer limit) {
        int resolvedOffset = (offset != null && offset >= 0) ? offset : DEFAULT_OFFSET;
        int resolvedLimit = (limit != null && limit > 0) ? limit : DEFAULT_LIMIT;
        // Fetch a page large enough to cover offset + limit, then skip the offset rows.
        // This correctly maps TMF record-level offset to Spring Data page-based pagination.
        int pageSize = resolvedOffset + resolvedLimit;
        Pageable pageable = PageRequest.of(0, pageSize);
        return repository.findAll(pageable)
                .getContent()
                .stream()
                .skip(resolvedOffset)
                .map(mapper::toApiModel)
                .toList();
    }

    public ProductOffering findByIdAsApiModel(String id, String fields) {
        return mapper.toApiModel(findEntityById(id));
    }

    public ProductOffering create(ProductOfferingFVO fvo) {
        ProductOfferingEntity entity = mapper.toEntity(fvo);
        entity.setId(UUID.randomUUID().toString());
        return mapper.toApiModel(repository.save(entity));
    }

    public void deleteById(String id) {
        findEntityById(id);
        repository.deleteById(id);
    }

    public ProductOffering patch(String id, ProductOfferingMVO mvo) {
        ProductOfferingEntity entity = findEntityById(id);
        mapper.partialUpdate(mvo, entity);
        return mapper.toApiModel(repository.save(entity));
    }

    private ProductOfferingEntity findEntityById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "ProductOffering with id '" + id + "' was not found"));
    }
}
