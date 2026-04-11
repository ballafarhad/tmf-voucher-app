package com.platform.tmf620.controller;

import com.platform.tmf620.generated.api.ProductOfferingApi;
import com.platform.tmf620.generated.model.ProductOffering;
import com.platform.tmf620.generated.model.ProductOfferingFVO;
import com.platform.tmf620.generated.model.ProductOfferingMVO;
import com.platform.tmf620.service.ProductOfferingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/tmf-api/productCatalogManagement/v5")
@RequiredArgsConstructor
public class ProductOfferingApiImpl implements ProductOfferingApi {

    private static final String PRODUCT_OFFERING_BASE_PATH =
            "/tmf-api/productCatalogManagement/v5/productOffering/";

    private final ProductOfferingService productOfferingService;

    @Override
    public ResponseEntity<ProductOffering> createProductOffering(ProductOfferingFVO productOfferingFVO, String fields) {
        ProductOffering created = productOfferingService.create(productOfferingFVO);
        URI location = URI.create(PRODUCT_OFFERING_BASE_PATH + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @Override
    public ResponseEntity<Void> deleteProductOffering(String id) {
        productOfferingService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<ProductOffering>> listProductOffering(String fields, Integer offset, Integer limit) {
        return ResponseEntity.ok(productOfferingService.findAllAsApiModel(fields, offset, limit));
    }

    @Override
    public ResponseEntity<ProductOffering> patchProductOffering(String id, ProductOfferingMVO productOfferingMVO, String fields) {
        return ResponseEntity.ok(productOfferingService.patch(id, productOfferingMVO));
    }

    @Override
    public ResponseEntity<ProductOffering> retrieveProductOffering(String id, String fields) {
        return ResponseEntity.ok(productOfferingService.findByIdAsApiModel(id, fields));
    }
}
