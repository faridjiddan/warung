package com.warung.transaction.client;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.warung.transaction.dto.ApiResponse;
import com.warung.transaction.dto.InventoryValidationRequestDto;
import com.warung.transaction.dto.InventoryValidationResultDto;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final RestClient inventoryRestClient;

    public List<InventoryValidationResultDto> validateBatch(List<InventoryValidationRequestDto> items) {
        ApiResponse<List<InventoryValidationResultDto>> response = inventoryRestClient.post()
                .uri("/api/products/validate-batch")
                .body(items)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (response == null || response.getData() == null || response.getData().isEmpty()) {
            throw new IllegalStateException("Respons validasi dari inventory-service tidak valid");
        }

        return response.getData();
    }
}