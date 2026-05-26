package com.microservice.pricecalculator.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * DTO for the price calculation request.
 */
public class PriceCalculationRequest {

    @NotEmpty(message = "At least one item is required")
    @Valid
    private List<CalculationItemRequest> items;

    private String customerType = "regular";

    private String promoCode;

    // Getters and Setters
    public List<CalculationItemRequest> getItems() {
        return items;
    }

    public void setItems(List<CalculationItemRequest> items) {
        this.items = items;
    }

    public String getCustomerType() {
        return customerType;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }
}
