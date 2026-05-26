package com.microservice.pricecalculator.dto;

/**
 * DTO representing a calculated item in the response.
 */
public class CalculatedItemResponse {

    private String name;
    private Double basePrice;
    private Integer quantity;
    private Double subtotal;
    private Double discountApplied;
    private Double finalSubtotal;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(Double basePrice) {
        this.basePrice = basePrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Double getDiscountApplied() {
        return discountApplied;
    }

    public void setDiscountApplied(Double discountApplied) {
        this.discountApplied = discountApplied;
    }

    public Double getFinalSubtotal() {
        return finalSubtotal;
    }

    public void setFinalSubtotal(Double finalSubtotal) {
        this.finalSubtotal = finalSubtotal;
    }
}
