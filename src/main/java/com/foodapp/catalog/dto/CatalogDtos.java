package com.foodapp.catalog.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class CatalogDtos {
    private CatalogDtos() {}

    public record CategoryDto(Long id, String name, String slug, String description) {}

    public record ProductImageDto(Long id, String imageUrl, String altText, int sortOrder) {}

    public record VariantDto(Long id, String name, BigDecimal priceDelta, boolean isDefault) {}

    public record AddonDto(Long id, String name, BigDecimal price, boolean veg) {}

    public record ProductCardDto(
            Long id,
            String name,
            String slug,
            String shortDescriptor,
            String categoryName,
            String categorySlug,
            boolean veg,
            String spiceLevel,
            BigDecimal price,
            BigDecimal compareAtPrice,
            int prepTimeMin,
            boolean available,
            int stockQty,
            BigDecimal ratingAvg,
            int ratingCount,
            String primaryImageUrl
    ) {}

    public record ProductPageResponse(
            List<ProductCardDto> items,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasMore
    ) {}

    public record ProductDetailDto(
            Long id,
            String name,
            String slug,
            String shortDescriptor,
            String description,
            String ingredients,
            String allergens,
            int calories,
            int proteinG,
            int carbsG,
            int fatG,
            int prepTimeMin,
            String spiceLevel,
            boolean veg,
            BigDecimal price,
            BigDecimal compareAtPrice,
            int stockQty,
            boolean available,
            BigDecimal ratingAvg,
            int ratingCount,
            CategoryDto category,
            List<ProductImageDto> images,
            List<VariantDto> variants,
            List<AddonDto> addons,
            Map<Integer, Long> ratingBreakdown
    ) {}

    public record RelatedProductsResponse(
            List<ProductCardDto> frequentlyOrderedTogether,
            List<ProductCardDto> youMayAlsoLike
    ) {}

    public record ReviewDto(
            Long id,
            String authorName,
            int rating,
            String title,
            String comment,
            boolean verifiedPurchase,
            LocalDateTime createdAt
    ) {}

    public record CreateReviewRequest(
            @Min(1) @Max(5) int rating,
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 2000) String comment
    ) {}

    public record AddCartItemRequest(
            @NotNull Long productId,
            Long variantId,
            List<Long> addonIds,
            @Min(1) @Max(10) int quantity,
            @Size(max = 255) String notes
    ) {}

    public record UpdateCartItemRequest(
            @Min(0) @Max(10) int quantity,
            @Size(max = 255) String notes
    ) {}

    public record CartItemDto(
            Long id,
            Long productId,
            String productName,
            String productSlug,
            String imageUrl,
            boolean veg,
            Long variantId,
            String variantName,
            List<AddonDto> addons,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal,
            String notes
    ) {}

    public record PriceBreakdownDto(
            BigDecimal subtotal,
            BigDecimal gstAmount,
            BigDecimal deliveryFee,
            BigDecimal discountAmount,
            BigDecimal totalAmount,
            String couponCode
    ) {}

    public record CartResponseDto(
            List<CartItemDto> items,
            int totalItems,
            PriceBreakdownDto pricing
    ) {}

    public record AddressRequest(
            @NotBlank @Size(max = 50) String label,
            @NotBlank @Size(max = 100) String recipientName,
            @NotBlank @Pattern(regexp = "^(\\+91)?[0-9\\s\\-]{7,15}$") String phone,
            @NotBlank @Size(max = 200) String line1,
            @Size(max = 200) String line2,
            @NotBlank @Size(max = 80) String city,
            @NotBlank @Size(max = 80) String state,
            @NotBlank @Pattern(regexp = "^\\d{6}$", message = "Enter a valid 6-digit pincode") String pincode,
            boolean isDefault
    ) {}

    public record AddressDto(
            Long id,
            String label,
            String recipientName,
            String phone,
            String line1,
            String line2,
            String city,
            String state,
            String pincode,
            boolean isDefault
    ) {}

    public record PlaceOrderRequest(
            @NotNull Long addressId,
            @NotBlank String paymentMethod, // RAZORPAY or COD
            String couponCode,
            @Size(max = 300) String notes
    ) {}

    public record VerifyRazorpayRequest(
            @NotBlank String orderNumber,
            @NotBlank String razorpayOrderId,
            @NotBlank String razorpayPaymentId,
            @NotBlank String razorpaySignature
    ) {}

    public record OrderItemDto(
            Long productId,
            String productName,
            String variantName,
            String addonSummary,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {}

    public record OrderDto(
            Long id,
            String orderNumber,
            String status,
            String paymentMethod,
            String paymentStatus,
            String razorpayOrderId,
            String razorpayKeyId,
            String addressSnapshot,
            PriceBreakdownDto pricing,
            String notes,
            LocalDateTime createdAt,
            List<OrderItemDto> items
    ) {}

    public record DeliveryCheckDto(
            String pincode,
            boolean serviceable,
            int etaMinutes,
            String message
    ) {}
}
