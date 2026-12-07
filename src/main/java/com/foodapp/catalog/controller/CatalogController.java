package com.foodapp.catalog.controller;

import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.catalog.dto.CatalogDtos.*;
import com.foodapp.catalog.service.CatalogService;
import com.foodapp.common.ApiResponse;
import com.foodapp.common.exception.UnauthorizedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@Tag(name = "Zaika Storefront", description = "Products, reviews, guest/user cart, wishlist, addresses, checkout, and orders.")
public class CatalogController {

    private final CatalogService catalogService;
    private final UserRepository userRepo;

    public CatalogController(CatalogService catalogService, UserRepository userRepo) {
        this.catalogService = catalogService;
        this.userRepo = userRepo;
    }

    @GetMapping("/api/catalog/categories")
    @Operation(summary = "List storefront categories")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> categories() {
        return ResponseEntity.ok(ApiResponse.success(200, "Categories loaded.", catalogService.listCategories()));
    }

    @GetMapping("/api/products")
    @Operation(summary = "Search & filter products with pagination")
    public ResponseEntity<ApiResponse<ProductPageResponse>> listProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean veg,
            @RequestParam(required = false) String spice,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "popular") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(200, "Products loaded.",
                catalogService.searchProducts(category, veg, spice, minPrice, maxPrice, minRating, q, sort, page, size)));
    }

    @GetMapping("/api/products/{slug}")
    @Operation(summary = "Get product detail by slug")
    public ResponseEntity<ApiResponse<ProductDetailDto>> productDetail(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(200, "Product loaded.", catalogService.getProductBySlug(slug)));
    }

    @GetMapping("/api/products/{slug}/related")
    @Operation(summary = "Get frequently ordered together and similar products")
    public ResponseEntity<ApiResponse<RelatedProductsResponse>> related(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(200, "Related products loaded.", catalogService.getRelatedProducts(slug)));
    }

    @GetMapping("/api/products/{id}/reviews")
    @Operation(summary = "Get paginated product reviews")
    public ResponseEntity<ApiResponse<Page<ReviewDto>>> reviews(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(200, "Reviews loaded.", catalogService.getReviews(id, page, size)));
    }

    @PostMapping("/api/products/{id}/reviews")
    @Operation(summary = "Submit a verified-purchase product review")
    public ResponseEntity<ApiResponse<ReviewDto>> addReview(
            @PathVariable Long id,
            @Valid @RequestBody CreateReviewRequest req,
            Authentication auth
    ) {
        User user = requireUser(auth);
        return ResponseEntity.ok(ApiResponse.success(200, "Review submitted.", catalogService.addReview(id, user, req)));
    }

    @GetMapping("/api/delivery/check")
    @Operation(summary = "Check pincode serviceability and ETA")
    public ResponseEntity<ApiResponse<DeliveryCheckDto>> checkDelivery(@RequestParam String pincode) {
        return ResponseEntity.ok(ApiResponse.success(200, "Delivery check complete.", catalogService.checkDelivery(pincode)));
    }

    // --- Cart ---

    @GetMapping("/api/cart")
    public ResponseEntity<ApiResponse<CartResponseDto>> getCart(
            @RequestParam(required = false) String coupon,
            Authentication auth,
            HttpServletRequest req,
            HttpServletResponse res
    ) {
        return ResponseEntity.ok(ApiResponse.success(200, "Cart loaded.", catalogService.getCart(optionalUser(auth), coupon, req, res)));
    }

    @PostMapping("/api/cart/items")
    public ResponseEntity<ApiResponse<CartResponseDto>> addToCart(
            @Valid @RequestBody AddCartItemRequest body,
            Authentication auth,
            HttpServletRequest req,
            HttpServletResponse res
    ) {
        return ResponseEntity.ok(ApiResponse.success(200, "Added to cart.", catalogService.addCartItem(optionalUser(auth), body, req, res)));
    }

    @PatchMapping("/api/cart/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponseDto>> updateCartItem(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest body,
            Authentication auth,
            HttpServletRequest req,
            HttpServletResponse res
    ) {
        return ResponseEntity.ok(ApiResponse.success(200, "Cart updated.", catalogService.updateCartItem(optionalUser(auth), itemId, body, req, res)));
    }

    @DeleteMapping("/api/cart/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponseDto>> removeCartItem(
            @PathVariable Long itemId,
            Authentication auth,
            HttpServletRequest req,
            HttpServletResponse res
    ) {
        return ResponseEntity.ok(ApiResponse.success(200, "Item removed.", catalogService.removeCartItem(optionalUser(auth), itemId, req, res)));
    }

    @PostMapping("/api/cart/merge")
    public ResponseEntity<ApiResponse<CartResponseDto>> mergeCart(Authentication auth, HttpServletRequest req, HttpServletResponse res) {
        return ResponseEntity.ok(ApiResponse.success(200, "Cart merged.", catalogService.mergeGuestCart(requireUser(auth), req, res)));
    }

    // --- Wishlist ---

    @GetMapping("/api/wishlist")
    public ResponseEntity<ApiResponse<List<ProductCardDto>>> wishlist(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(200, "Wishlist loaded.", catalogService.getWishlist(requireUser(auth).getId())));
    }

    @PostMapping("/api/wishlist/{productId}")
    public ResponseEntity<ApiResponse<Void>> addWishlist(@PathVariable Long productId, Authentication auth) {
        catalogService.addToWishlist(requireUser(auth).getId(), productId);
        return ResponseEntity.ok(ApiResponse.success(200, "Saved to wishlist.", null));
    }

    @DeleteMapping("/api/wishlist/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeWishlist(@PathVariable Long productId, Authentication auth) {
        catalogService.removeFromWishlist(requireUser(auth).getId(), productId);
        return ResponseEntity.ok(ApiResponse.success(200, "Removed from wishlist.", null));
    }

    // --- Addresses ---

    @GetMapping("/api/addresses")
    public ResponseEntity<ApiResponse<List<AddressDto>>> listAddresses(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(200, "Addresses loaded.", catalogService.listAddresses(requireUser(auth).getId())));
    }

    @PostMapping("/api/addresses")
    public ResponseEntity<ApiResponse<AddressDto>> createAddress(@Valid @RequestBody AddressRequest body, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(200, "Address saved.", catalogService.createAddress(requireUser(auth).getId(), body)));
    }

    @DeleteMapping("/api/addresses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable Long id, Authentication auth) {
        catalogService.deleteAddress(requireUser(auth).getId(), id);
        return ResponseEntity.ok(ApiResponse.success(200, "Address deleted.", null));
    }

    // --- Checkout & Orders ---

    @PostMapping("/api/checkout/place-order")
    public ResponseEntity<ApiResponse<OrderDto>> placeOrder(@Valid @RequestBody PlaceOrderRequest body, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(200, "Order placed.", catalogService.placeOrder(requireUser(auth), body)));
    }

    @PostMapping("/api/checkout/verify-razorpay")
    public ResponseEntity<ApiResponse<OrderDto>> verifyRazorpay(@Valid @RequestBody VerifyRazorpayRequest body, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(200, "Payment verified.", catalogService.verifyRazorpayPayment(requireUser(auth), body)));
    }

    @PostMapping("/api/payments/webhook")
    public ResponseEntity<Void> webhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature
    ) {
        catalogService.handleRazorpayWebhook(payload, signature);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/orders")
    public ResponseEntity<ApiResponse<List<OrderDto>>> listOrders(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(200, "Orders loaded.", catalogService.listOrders(requireUser(auth).getId())));
    }

    @GetMapping("/api/orders/{orderNumber}")
    public ResponseEntity<ApiResponse<OrderDto>> getOrder(@PathVariable String orderNumber, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(200, "Order loaded.", catalogService.getOrder(requireUser(auth).getId(), orderNumber)));
    }

    private User optionalUser(Authentication auth) {
        if (auth == null || auth.getName() == null) return null;
        return userRepo.findByUsername(auth.getName()).orElse(null);
    }

    private User requireUser(Authentication auth) {
        User u = optionalUser(auth);
        if (u == null) throw new UnauthorizedException("Authentication required.");
        return u;
    }
}
