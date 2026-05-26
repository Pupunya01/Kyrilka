"""
Python Microservice - Product Price Calculator
Handles product validation and orchestrates price calculation with Java service
"""

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from typing import Optional, List
import httpx
import os

app = FastAPI(
    title="Python Product Service",
    description="Microservice for product validation and price calculation orchestration",
    version="1.0.0"
)

JAVA_SERVICE_URL = os.getenv("JAVA_SERVICE_URL", "http://java-service:8081")


class ProductItem(BaseModel):
    """Represents a single product item"""
    name: str = Field(..., min_length=1, max_length=200, description="Product name")
    price: float = Field(..., gt=0, description="Base price of the product")
    quantity: int = Field(..., ge=1, description="Quantity of items")
    category: str = Field(..., description="Product category (electronics, clothing, food, books)")


class PriceCalculationRequest(BaseModel):
    """Request model for price calculation"""
    items: List[ProductItem] = Field(..., min_length=1, description="List of product items")
    customer_type: str = Field(default="regular", description="Customer type: regular, premium, vip")
    promo_code: Optional[str] = Field(default=None, description="Optional promotional code")


class CalculatedItem(BaseModel):
    """Calculated item with pricing details"""
    name: str
    base_price: float
    quantity: int
    subtotal: float
    discount_applied: float
    final_subtotal: float


class PriceCalculationResponse(BaseModel):
    """Response model with complete price calculation"""
    items: List[CalculatedItem]
    total_base_amount: float
    total_discount: float
    tax_amount: float
    final_total: float
    customer_type: str
    currency: str = "USD"


class HealthResponse(BaseModel):
    """Health check response"""
    status: str
    service: str
    version: str
    java_service_available: bool


@app.get("/health", response_model=HealthResponse, tags=["Health"])
async def health_check():
    """
    Health check endpoint to verify service status
    """
    java_available = False
    try:
        async with httpx.AsyncClient(timeout=5.0) as client:
            response = await client.get(f"{JAVA_SERVICE_URL}/health")
            java_available = response.status_code == 200
    except Exception:
        pass
    
    return HealthResponse(
        status="healthy",
        service="python-product-service",
        version="1.0.0",
        java_service_available=java_available
    )


@app.post("/api/process", response_model=PriceCalculationResponse, tags=["Processing"])
async def process_order(request: PriceCalculationRequest):
    """
    Process a product order:
    1. Validates product items
    2. Sends data to Java service for price calculation
    3. Returns complete pricing information
    
    This endpoint demonstrates inter-service communication where Python
    orchestrates the request and Java performs the actual calculation.
    """
    # Validate categories
    valid_categories = {"electronics", "clothing", "food", "books"}
    for item in request.items:
        if item.category.lower() not in valid_categories:
            raise HTTPException(
                status_code=400,
                detail=f"Invalid category '{item.category}'. Valid categories: {valid_categories}"
            )
        if item.customer_type not in ["regular", "premium", "vip"]:
            raise HTTPException(
                status_code=400,
                detail="Invalid customer type. Valid types: regular, premium, vip"
            )
    
    # Prepare data for Java service
    java_request = {
        "items": [
            {
                "name": item.name,
                "price": item.price,
                "quantity": item.quantity,
                "category": item.category.lower()
            }
            for item in request.items
        ],
        "customerType": request.customer_type,
        "promoCode": request.promo_code
    }
    
    # Call Java service for price calculation
    try:
        async with httpx.AsyncClient(timeout=30.0) as client:
            response = await client.post(
                f"{JAVA_SERVICE_URL}/api/calculate",
                json=java_request
            )
            response.raise_for_status()
            java_response = response.json()
    except httpx.HTTPError as e:
        raise HTTPException(
            status_code=503,
            detail=f"Java service unavailable: {str(e)}"
        )
    except Exception as e:
        raise HTTPException(
            status_code=500,
            detail=f"Error processing request: {str(e)}"
        )
    
    # Transform Java response to our response format
    calculated_items = [
        CalculatedItem(
            name=item["name"],
            base_price=item["basePrice"],
            quantity=item["quantity"],
            subtotal=item["subtotal"],
            discount_applied=item["discountApplied"],
            final_subtotal=item["finalSubtotal"]
        )
        for item in java_response["items"]
    ]
    
    return PriceCalculationResponse(
        items=calculated_items,
        total_base_amount=java_response["totalBaseAmount"],
        total_discount=java_response["totalDiscount"],
        tax_amount=java_response["taxAmount"],
        final_total=java_response["finalTotal"],
        customer_type=request.customer_type,
        currency="USD"
    )


@app.get("/api/categories", tags=["Information"])
async def get_categories():
    """
    Get list of valid product categories
    """
    return {
        "categories": ["electronics", "clothing", "food", "books"],
        "descriptions": {
            "electronics": "Electronic devices and gadgets (10% tax)",
            "clothing": "Apparel and accessories (5% tax)",
            "food": "Food and beverages (3% tax)",
            "books": "Books and publications (0% tax)"
        }
    }


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8080)
