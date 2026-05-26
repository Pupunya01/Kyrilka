package com.microservice.pricecalculator.controller;

import com.microservice.pricecalculator.dto.PriceCalculationRequest;
import com.microservice.pricecalculator.dto.PriceCalculationResponse;
import com.microservice.pricecalculator.service.PriceCalculatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for price calculation operations.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Price Calculator", description = "API for price calculations with discounts and taxes")
public class PriceCalculatorController {

    private final PriceCalculatorService calculatorService;

    public PriceCalculatorController(PriceCalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    @Operation(summary = "Health Check", description = "Check if the service is running")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "healthy");
        response.put("service", "java-price-calculator");
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }

    /**
     * Calculate prices for a list of items with discounts and taxes.
     * 
     * This endpoint receives item data from the Python service,
     * applies customer discounts, promo codes, and category-based taxes,
     * then returns the calculated prices.
     */
    @PostMapping("/calculate")
    @Operation(
        summary = "Calculate Price",
        description = "Calculate total price for items with applicable discounts and taxes. " +
                     "Customer types: regular (0% discount), premium (10% discount), vip (20% discount). " +
                     "Promo code SAVE15 gives additional 15% off. " +
                     "Tax rates by category: electronics (10%), clothing (5%), food (3%), books (0%)."
    )
    public ResponseEntity<PriceCalculationResponse> calculate(
            @Valid @RequestBody PriceCalculationRequest request) {
        
        PriceCalculationResponse response = calculatorService.calculate(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Get information about tax rates.
     */
    @GetMapping("/tax-rates")
    @Operation(summary = "Get Tax Rates", description = "Returns tax rates for different product categories")
    public ResponseEntity<Map<String, Object>> getTaxRates() {
        Map<String, Object> response = new HashMap<>();
        response.put("taxRates", calculatorService.getTaxRates());
        response.put("descriptions", Map.of(
            "electronics", "Electronic devices and gadgets (10%)",
            "clothing", "Apparel and accessories (5%)",
            "food", "Food and beverages (3%)",
            "books", "Books and publications (0%)"
        ));
        return ResponseEntity.ok(response);
    }
}
