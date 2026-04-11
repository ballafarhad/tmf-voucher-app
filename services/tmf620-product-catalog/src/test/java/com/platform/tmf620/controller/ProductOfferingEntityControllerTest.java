package com.platform.tmf620.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.tmf620.exception.ResourceNotFoundException;
import com.platform.tmf620.generated.model.ProductOffering;
import com.platform.tmf620.generated.model.ProductOfferingFVO;
import com.platform.tmf620.generated.model.ProductOfferingMVO;
import com.platform.tmf620.service.ProductOfferingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProductOfferingApiImpl.class)
class ProductOfferingEntityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductOfferingService productOfferingService;

    private static final String BASE_URL = "/tmf-api/productCatalogManagement/v5/productOffering";

    private ProductOffering buildApiModel(String id, String name, String status) {
        ProductOffering api = new ProductOffering();
        api.setId(id);
        api.setName(name);
        api.setLifecycleStatus(status);
        api.setAtType("ProductOffering");
        api.setAtBaseType("ProductOffering");
        return api;
    }

    private ProductOfferingFVO buildFvo(String name, String status) {
        return new ProductOfferingFVO("ProductOffering", OffsetDateTime.now(), status, name);
    }

    // --- createProductOffering ---

    @Test
    void createProductOffering_validRequest_returns201WithLocationHeader() throws Exception {
        ProductOfferingFVO fvo = buildFvo("New Offering", "Active");
        ProductOffering created = buildApiModel("gen-id-001", "New Offering", "Active");

        when(productOfferingService.create(any(ProductOfferingFVO.class))).thenReturn(created);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fvo)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        "/tmf-api/productCatalogManagement/v5/productOffering/gen-id-001"))
                .andExpect(jsonPath("$.id").value("gen-id-001"))
                .andExpect(jsonPath("$.name").value("New Offering"))
                .andExpect(jsonPath("$.lifecycleStatus").value("Active"));
    }

    @Test
    void createProductOffering_responseIncludesTmfTypeField() throws Exception {
        ProductOfferingFVO fvo = buildFvo("Voucher Pack", "Active");
        ProductOffering created = buildApiModel("gen-id-002", "Voucher Pack", "Active");

        when(productOfferingService.create(any(ProductOfferingFVO.class))).thenReturn(created);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fvo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.@type").value("ProductOffering"))
                .andExpect(jsonPath("$.@baseType").value("ProductOffering"));
    }

    // --- retrieveProductOffering ---

    @Test
    void retrieveProductOffering_existingId_returns200() throws Exception {
        ProductOffering api = buildApiModel("id-001", "Xbox Game Pass", "Active");
        when(productOfferingService.findByIdAsApiModel(eq("id-001"), any())).thenReturn(api);

        mockMvc.perform(get(BASE_URL + "/id-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-001"))
                .andExpect(jsonPath("$.name").value("Xbox Game Pass"))
                .andExpect(jsonPath("$.@type").value("ProductOffering"));
    }

    @Test
    void retrieveProductOffering_nonExistingId_returns404WithTmfError() throws Exception {
        when(productOfferingService.findByIdAsApiModel(eq("missing"), any()))
                .thenThrow(new ResourceNotFoundException("ProductOffering with id 'missing' was not found"));

        mockMvc.perform(get(BASE_URL + "/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"))
                .andExpect(jsonPath("$.reason").value("Resource Not Found"))
                .andExpect(jsonPath("$.message").value("ProductOffering with id 'missing' was not found"))
                .andExpect(jsonPath("$.@type").value("Error"));
    }

    // --- listProductOffering ---

    @Test
    void listProductOffering_noParams_returns200WithList() throws Exception {
        when(productOfferingService.findAllAsApiModel(any(), any(), any()))
                .thenReturn(List.of(
                        buildApiModel("1", "Xbox Game Pass", "Active"),
                        buildApiModel("2", "PlayStation Plus", "Active")
                ));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[1].id").value("2"));
    }

    @Test
    void listProductOffering_withOffsetAndLimit_passesParamsToService() throws Exception {
        when(productOfferingService.findAllAsApiModel(any(), eq(2), eq(5)))
                .thenReturn(List.of(buildApiModel("3", "Steam Card", "Active")));

        mockMvc.perform(get(BASE_URL).param("offset", "2").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void listProductOffering_emptyResult_returns200WithEmptyArray() throws Exception {
        when(productOfferingService.findAllAsApiModel(any(), any(), any()))
                .thenReturn(List.of());

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // --- patchProductOffering ---

    @Test
    void patchProductOffering_existingId_returns200WithUpdatedResource() throws Exception {
        ProductOfferingMVO mvo = new ProductOfferingMVO("ProductOffering");
        mvo.setName("Updated Name");
        mvo.setLifecycleStatus("Retired");

        ProductOffering updated = buildApiModel("id-001", "Updated Name", "Retired");
        when(productOfferingService.patch(eq("id-001"), any(ProductOfferingMVO.class))).thenReturn(updated);

        mockMvc.perform(patch(BASE_URL + "/id-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mvo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-001"))
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.lifecycleStatus").value("Retired"));
    }

    @Test
    void patchProductOffering_nonExistingId_returns404() throws Exception {
        ProductOfferingMVO mvo = new ProductOfferingMVO("ProductOffering");

        when(productOfferingService.patch(eq("not-found"), any(ProductOfferingMVO.class)))
                .thenThrow(new ResourceNotFoundException("ProductOffering with id 'not-found' was not found"));

        mockMvc.perform(patch(BASE_URL + "/not-found")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mvo)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"));
    }

    // --- deleteProductOffering ---

    @Test
    void deleteProductOffering_existingId_returns204() throws Exception {
        doNothing().when(productOfferingService).deleteById("id-001");

        mockMvc.perform(delete(BASE_URL + "/id-001"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteProductOffering_nonExistingId_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("ProductOffering with id 'ghost' was not found"))
                .when(productOfferingService).deleteById("ghost");

        mockMvc.perform(delete(BASE_URL + "/ghost"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"))
                .andExpect(jsonPath("$.message").value("ProductOffering with id 'ghost' was not found"));
    }
}
