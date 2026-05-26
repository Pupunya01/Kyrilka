package com.microservice.pricecalculator.service;

import com.microservice.pricecalculator.dto.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class that performs price calculations including discounts and taxes.
 * 
 * Business Logic:
 * - Customer type discounts: regular (0%), premium (10%), vip (20%)
 * - Promo code discount: SAVE15 (15% additional)
 * - Category-based tax rates: electronics (10%), clothing (5%), food (3%), books (0%)
 */
@Service
public class PriceCalculatorService {

    private static final Map<String, Double> TAX_RATES = new HashMap<>();
    static {
        TAX_RATES.put("electronics", 0.10);
        TAX_RATES.put("clothing", 0.05);
        TAX_RATES.put("food", 0.03);
        TAX_RATES.put("books", 0.00);
    }

    private static final Map<String, Double> CUSTOMER_DISCOUNTS = new HashMap<>();
    static {
        CUSTOMER_DISCOUNTS.put("regular", 0.00);
        CUSTOMER_DISCOUNTS.put("premium", 0.10);
        CUSTOMER_DISCOUNTS.put("vip", 0.20);
    }

    /**
     * Calculate the total price for a list of items with applicable discounts and taxes.
     *
     * @param request The calculation request containing items and customer info
     * @return The calculated price response
     */
    public PriceCalculationResponse calculate(PriceCalculationRequest request) {
        List<CalculatedItemResponse> calculatedItems = new ArrayList<>();
        double totalBaseAmount = 0.0;
        double totalDiscount = 0.0;
        double totalTax = 0.0;

        // Get customer discount rate
        double customerDiscountRate = CUSTOMER_DISCOUNTS.getOrDefault(
            request.getCustomerType().toLowerCase(), 0.0);

        // Check for promo code
        double promoDiscountRate = 0.0;
        if (request.getPromoCode() != null && request.getPromoCode().equalsIgnoreCase("SAVE15")) {
            promoDiscountRate = 0.15;
        }

        // Process each item
        for (CalculationItemRequest item : request.getItems()) {
            CalculatedItemResponse calculatedItem = new CalculatedItemResponse();
            
            calculatedItem.setName(item.getName());
            calculatedItem.setBasePrice(item.getPrice());
            calculatedItem.setQuantity(item.getQuantity());

            // Calculate subtotal (base price * quantity)
            double subtotal = item.getPrice() * item.getQuantity();
            calculatedItem.setSubtotal(round(subtotal));
            totalBaseAmount += subtotal;

            // Apply discounts
            double itemDiscount = subtotal * customerDiscountRate;
            if (promoDiscountRate > 0) {
                itemDiscount += (subtotal - itemDiscount) * promoDiscountRate;
            }
            calculatedItem.setDiscountApplied(round(itemDiscount));
            totalDiscount += itemDiscount;

            double afterDiscount = subtotal - itemDiscount;
            calculatedItem.setFinalSubtotal(round(afterDiscount));

            // Calculate tax based on category
            String category = item.getCategory().toLowerCase();
            double taxRate = TAX_RATES.getOrDefault(category, 0.05); // default 5% if unknown
            double itemTax = afterDiscount * taxRate;
            totalTax += itemTax;

            calculatedItems.add(calculatedItem);
        }

        // Build response
        PriceCalculationResponse response = new PriceCalculationResponse();
        response.setItems(calculatedItems);
        response.setTotalBaseAmount(round(totalBaseAmount));
        response.setTotalDiscount(round(totalDiscount));
        response.setTaxAmount(round(totalTax));
        response.setFinalTotal(round(totalBaseAmount - totalDiscount + totalTax));

        return response;
    }

    /**
     * Round to 2 decimal places for currency values.
     */
    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * Get available tax rates for documentation purposes.
     */
    public Map<String, Double> getTaxRates() {
        return new HashMap<>(TAX_RATES);
    }
}
