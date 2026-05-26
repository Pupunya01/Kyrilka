package com.microservice.pricecalculator.dto;

import java.util.List;

/**
 * DTO for the price calculation response.
 */
public class PriceCalculationResponse {

    private List<CalculatedItemResponse> items;
    private Double totalBaseAmount;
    private Double totalDiscount;
    private Double taxAmount;
    private Double finalTotal;

    // Getters and Setters
    public List<CalculatedItemResponse> getItems() {
        return items;
    }

    public void setItems(List<CalculatedItemResponse> items) {
        this.items = items;
    }

    public Double getTotalBaseAmount() {
        return totalBaseAmount;
    }

    public void setTotalBaseAmount(Double totalBaseAmount) {
        this.totalBaseAmount = totalBaseAmount;
    }

    public Double getTotalDiscount() {
        return totalDiscount;
    }

    public void setTotalDiscount(Double totalDiscount) {
        this.totalDiscount = totalDiscount;
    }

    public Double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(Double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public Double getFinalTotal() {
        return finalTotal;
    }

    public void setFinalTotal(Double finalTotal) {
        this.finalTotal = finalTotal;
    }
}
