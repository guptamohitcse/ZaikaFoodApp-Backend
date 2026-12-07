package com.foodapp.catalog.service;

import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.catalog.dto.CatalogDtos.*;
import com.foodapp.catalog.entity.*;
import com.foodapp.catalog.repository.*;
import com.foodapp.common.exception.BadRequestException;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.common.service.ZaikaEmailService;
import com.foodapp.security.CryptoUtil;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CatalogService {

    private static final Logger log = LoggerFactory.getLogger(CatalogService.class);
    private static final String GUEST_CART_COOKIE = "zaika_guest_cart";

    private final CatalogCategoryRepository categoryRepo;
    private final CatalogProductRepository productRepo;
    private final CatalogReviewRepository reviewRepo;
    private final CatalogCartRepository cartRepo;
    private final CatalogCouponRepository couponRepo;
    private final CatalogOrderRepository orderRepo;
    private final CatalogWishlistRepository wishlistRepo;
    private final CatalogAddressRepository addressRepo;
    private final UserRepository userRepo;
    private final ZaikaEmailService emailService;

    private final String razorpayKeyId;
    private final String razorpayKeySecret;
    private final String razorpayWebhookSecret;
    private final boolean cookieSecure;

    public CatalogService(
            CatalogCategoryRepository categoryRepo,
            CatalogProductRepository productRepo,
            CatalogReviewRepository reviewRepo,
            CatalogCartRepository cartRepo,
            CatalogCouponRepository couponRepo,
            CatalogOrderRepository orderRepo,
            CatalogWishlistRepository wishlistRepo,
            CatalogAddressRepository addressRepo,
            UserRepository userRepo,
            ZaikaEmailService emailService,
            @Value("${razorpay.key.id:}") String razorpayKeyId,
            @Value("${razorpay.key.secret:}") String razorpayKeySecret,
            @Value("${razorpay.key.webhook-secret:}") String razorpayWebhookSecret,
            @Value("${app.cookie.secure:false}") boolean cookieSecure
    ) {
        this.categoryRepo = categoryRepo;
        this.productRepo = productRepo;
        this.reviewRepo = reviewRepo;
        this.cartRepo = cartRepo;
        this.couponRepo = couponRepo;
        this.orderRepo = orderRepo;
        this.wishlistRepo = wishlistRepo;
        this.addressRepo = addressRepo;
        this.userRepo = userRepo;
        this.emailService = emailService;
        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;
        this.razorpayWebhookSecret = razorpayWebhookSecret;
        this.cookieSecure = cookieSecure;
    }

    public List<CategoryDto> listCategories() {
        return categoryRepo.findAllByOrderByDisplayOrderAsc().stream()
                .map(c -> new CategoryDto(c.getId(), c.getName(), c.getSlug(), c.getDescription()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductPageResponse searchProducts(
            String categorySlug,
            Boolean veg,
            String spice,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            BigDecimal minRating,
            String q,
            String sort,
            int page,
            int size
    ) {
        Sort springSort = switch (sort == null ? "popular" : sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "rating" -> Sort.by(Sort.Direction.DESC, "ratingAvg");
            default -> Sort.by(Sort.Direction.DESC, "ratingCount");
        };
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(24, Math.max(1, size)), springSort);
        String cleanQ = (q == null || q.isBlank()) ? null : q.trim();
        String cleanCat = (categorySlug == null || categorySlug.isBlank() || "all".equalsIgnoreCase(categorySlug)) ? null : categorySlug.trim();
        String cleanSpice = (spice == null || spice.isBlank()) ? null : spice.trim().toUpperCase();

        Page<CatalogProduct> result = productRepo.searchProducts(cleanCat, veg, cleanSpice, minPrice, maxPrice, minRating, cleanQ, pageable);
        List<ProductCardDto> items = result.getContent().stream().map(this::toCardDto).toList();
        return new ProductPageResponse(items, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(), result.hasNext());
    }

    @Transactional(readOnly = true)
    public ProductDetailDto getProductBySlug(String slug) {
        CatalogProduct p = productRepo.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Dish not found: " + slug));

        List<ProductImageDto> images = p.getImages().stream()
                .map(i -> new ProductImageDto(i.getId(), i.getImageUrl(), i.getAltText(), i.getSortOrder()))
                .toList();
        List<VariantDto> variants = p.getVariants().stream()
                .map(v -> new VariantDto(v.getId(), v.getName(), v.getPriceDelta(), v.isDefault()))
                .toList();
        List<AddonDto> addons = p.getAddons().stream()
                .map(a -> new AddonDto(a.getId(), a.getName(), a.getPrice(), a.isVeg()))
                .toList();

        List<CatalogReview> reviews = reviewRepo.findByProductId(p.getId());
        Map<Integer, Long> breakdown = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            int s = star;
            breakdown.put(star, reviews.stream().filter(r -> r.getRating() == s).count());
        }

        return new ProductDetailDto(
                p.getId(), p.getName(), p.getSlug(), p.getShortDescriptor(), p.getDescription(),
                p.getIngredients(), p.getAllergens(), p.getCalories(), p.getProteinG(), p.getCarbsG(), p.getFatG(),
                p.getPrepTimeMin(), p.getSpiceLevel(), p.isVeg(), p.getPrice(), p.getCompareAtPrice(),
                p.getStockQty(), p.isAvailable(), p.getRatingAvg(), p.getRatingCount(),
                new CategoryDto(p.getCategory().getId(), p.getCategory().getName(), p.getCategory().getSlug(), p.getCategory().getDescription()),
                images, variants, addons, breakdown
        );
    }

    @Transactional(readOnly = true)
    public RelatedProductsResponse getRelatedProducts(String slug) {
        CatalogProduct p = productRepo.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Dish not found."));
        List<ProductCardDto> frequently = productRepo.findTop4ByCategoryIdNotOrderByRatingCountDesc(p.getCategory().getId())
                .stream().map(this::toCardDto).toList();
        List<ProductCardDto> similar = productRepo.findTop4ByCategoryIdAndIdNotOrderByRatingAvgDesc(p.getCategory().getId(), p.getId())
                .stream().map(this::toCardDto).toList();
        return new RelatedProductsResponse(frequently, similar);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDto> getReviews(Long productId, int page, int size) {
        Page<CatalogReview> reviews = reviewRepo.findByProductIdOrderByCreatedAtDesc(productId, PageRequest.of(page, size));
        return reviews.map(r -> {
            String author = userRepo.findById(r.getUserId()).map(User::getFullName).orElse("Zaika Guest");
            return new ReviewDto(r.getId(), author, r.getRating(), r.getTitle(), r.getComment(), r.isVerifiedPurchase(), r.getCreatedAt());
        });
    }

    @Transactional
    public ReviewDto addReview(Long productId, User user, CreateReviewRequest req) {
        CatalogProduct product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Dish not found."));
        boolean purchased = orderRepo.hasUserPurchasedProduct(user.getId(), productId);
        if (!purchased) {
            throw new BadRequestException("Only verified customers who ordered this dish can submit a review.");
        }
        CatalogReview review = new CatalogReview();
        review.setProductId(productId);
        review.setUserId(user.getId());
        review.setRating(req.rating());
        review.setTitle(req.title().trim());
        review.setComment(req.comment().trim());
        review.setVerifiedPurchase(true);
        review = reviewRepo.save(review);

        List<CatalogReview> all = reviewRepo.findByProductId(productId);
        double avg = all.stream().mapToInt(CatalogReview::getRating).average().orElse(4.8);
        product.setRatingAvg(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        product.setRatingCount(all.size());
        productRepo.save(product);

        return new ReviewDto(review.getId(), user.getFullName(), review.getRating(), review.getTitle(), review.getComment(), true, review.getCreatedAt());
    }

    public DeliveryCheckDto checkDelivery(String pincode) {
        if (pincode == null || !pincode.matches("^\\d{6}$")) {
            throw new BadRequestException("Enter a valid 6-digit pincode.");
        }
        boolean serviceable = !pincode.startsWith("0");
        int eta = serviceable ? (22 + (Integer.parseInt(pincode.substring(4)) % 14)) : 0;
        return new DeliveryCheckDto(pincode, serviceable, eta,
                serviceable ? "Express delivery available in " + eta + " mins" : "Outside current delivery zone");
    }

    // --- Cart (Guest Cookie + User Merge) ---

    @Transactional
    public CartResponseDto getCart(User user, String couponCode, HttpServletRequest req, HttpServletResponse res) {
        CatalogCart cart = resolveOrCreateCart(user, req, res);
        return buildCartResponse(cart, couponCode);
    }

    @Transactional
    public CartResponseDto addCartItem(User user, AddCartItemRequest reqDto, HttpServletRequest req, HttpServletResponse res) {
        CatalogProduct product = productRepo.findById(reqDto.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Dish not found."));
        if (!product.isAvailable() || product.getStockQty() < reqDto.quantity()) {
            throw new BadRequestException("This dish is currently out of stock.");
        }

        CatalogCart cart = resolveOrCreateCart(user, req, res);
        String addonCsv = reqDto.addonIds() == null ? "" :
                reqDto.addonIds().stream().sorted().map(String::valueOf).collect(Collectors.joining(","));

        Optional<CatalogCartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId())
                        && Objects.equals(i.getVariantId(), reqDto.variantId())
                        && Objects.equals(Optional.ofNullable(i.getAddonIdsCsv()).orElse(""), addonCsv))
                .findFirst();

        if (existing.isPresent()) {
            CatalogCartItem item = existing.get();
            item.setQuantity(Math.min(10, item.getQuantity() + reqDto.quantity()));
            if (reqDto.notes() != null) item.setNotes(reqDto.notes());
        } else {
            CatalogCartItem item = new CatalogCartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setVariantId(reqDto.variantId());
            item.setAddonIdsCsv(addonCsv);
            item.setQuantity(reqDto.quantity());
            item.setNotes(reqDto.notes());
            cart.getItems().add(item);
        }
        cart = cartRepo.save(cart);
        return buildCartResponse(cart, null);
    }

    @Transactional
    public CartResponseDto updateCartItem(User user, Long itemId, UpdateCartItemRequest reqDto, HttpServletRequest req, HttpServletResponse res) {
        CatalogCart cart = resolveOrCreateCart(user, req, res);
        CatalogCartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found."));

        if (reqDto.quantity() <= 0) {
            cart.getItems().remove(item);
        } else {
            item.setQuantity(reqDto.quantity());
            if (reqDto.notes() != null) item.setNotes(reqDto.notes());
        }
        cart = cartRepo.save(cart);
        return buildCartResponse(cart, null);
    }

    @Transactional
    public CartResponseDto removeCartItem(User user, Long itemId, HttpServletRequest req, HttpServletResponse res) {
        CatalogCart cart = resolveOrCreateCart(user, req, res);
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        cart = cartRepo.save(cart);
        return buildCartResponse(cart, null);
    }

    @Transactional
    public CartResponseDto mergeGuestCart(User user, HttpServletRequest req, HttpServletResponse res) {
        String guestToken = extractCookie(req, GUEST_CART_COOKIE);
        CatalogCart userCart = cartRepo.findByUserId(user.getId()).orElseGet(() -> {
            CatalogCart c = new CatalogCart();
            c.setUserId(user.getId());
            return cartRepo.save(c);
        });
        if (guestToken != null) {
            cartRepo.findByGuestToken(guestToken).ifPresent(guestCart -> {
                for (CatalogCartItem gi : guestCart.getItems()) {
                    CatalogCartItem copy = new CatalogCartItem();
                    copy.setCart(userCart);
                    copy.setProduct(gi.getProduct());
                    copy.setVariantId(gi.getVariantId());
                    copy.setAddonIdsCsv(gi.getAddonIdsCsv());
                    copy.setQuantity(gi.getQuantity());
                    copy.setNotes(gi.getNotes());
                    userCart.getItems().add(copy);
                }
                cartRepo.save(userCart);
                cartRepo.delete(guestCart);
            });
            ResponseCookie cleared = ResponseCookie.from(GUEST_CART_COOKIE, "").path("/").maxAge(0).build();
            res.addHeader(HttpHeaders.SET_COOKIE, cleared.toString());
        }
        return buildCartResponse(userCart, null);
    }

    // --- Wishlist & Addresses ---

    @Transactional(readOnly = true)
    public List<ProductCardDto> getWishlist(Long userId) {
        List<Long> ids = wishlistRepo.findByUserId(userId).stream().map(CatalogWishlist::getProductId).toList();
        return productRepo.findAllById(ids).stream().map(this::toCardDto).toList();
    }

    @Transactional
    public void addToWishlist(Long userId, Long productId) {
        if (wishlistRepo.findByUserIdAndProductId(userId, productId).isEmpty()) {
            CatalogWishlist wl = new CatalogWishlist();
            wl.setUserId(userId);
            wl.setProductId(productId);
            wishlistRepo.save(wl);
        }
    }

    @Transactional
    public void removeFromWishlist(Long userId, Long productId) {
        wishlistRepo.deleteByUserIdAndProductId(userId, productId);
    }

    @Transactional(readOnly = true)
    public List<AddressDto> listAddresses(Long userId) {
        return addressRepo.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId).stream()
                .map(a -> new AddressDto(a.getId(), a.getLabel(), a.getRecipientName(), a.getPhone(),
                        a.getLine1(), a.getLine2(), a.getCity(), a.getState(), a.getPincode(), a.isDefault()))
                .toList();
    }

    @Transactional
    public AddressDto createAddress(Long userId, AddressRequest req) {
        CatalogAddress addr = new CatalogAddress();
        addr.setUserId(userId);
        addr.setLabel(req.label().trim());
        addr.setRecipientName(req.recipientName().trim());
        addr.setPhone(req.phone().trim());
        addr.setLine1(req.line1().trim());
        addr.setLine2(req.line2() != null ? req.line2().trim() : null);
        addr.setCity(req.city().trim());
        addr.setState(req.state().trim());
        addr.setPincode(req.pincode().trim());
        addr.setDefault(req.isDefault());
        addr = addressRepo.save(addr);
        return new AddressDto(addr.getId(), addr.getLabel(), addr.getRecipientName(), addr.getPhone(),
                addr.getLine1(), addr.getLine2(), addr.getCity(), addr.getState(), addr.getPincode(), addr.isDefault());
    }

    @Transactional
    public void deleteAddress(Long userId, Long id) {
        addressRepo.findById(id).ifPresent(a -> {
            if (a.getUserId().equals(userId)) addressRepo.delete(a);
        });
    }

    // --- Checkout & Orders ---

    @Transactional
    public OrderDto placeOrder(User user, PlaceOrderRequest req) {
        if (!user.isEmailVerified()) {
            throw new BadRequestException("Please verify your email address before placing an order.");
        }
        CatalogCart cart = cartRepo.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Your cart is empty."));
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Your cart is empty.");
        }

        CatalogAddress address = addressRepo.findById(req.addressId())
                .filter(a -> a.getUserId().equals(user.getId()))
                .orElseThrow(() -> new BadRequestException("Selected delivery address not found."));

        CartResponseDto cartSummary = buildCartResponse(cart, req.couponCode());
        PriceBreakdownDto pricing = cartSummary.pricing();

        // Stock validation & atomic decrement
        for (CatalogCartItem ci : cart.getItems()) {
            CatalogProduct p = ci.getProduct();
            if (!p.isAvailable() || p.getStockQty() < ci.getQuantity()) {
                throw new BadRequestException(p.getName() + " does not have enough stock.");
            }
            p.setStockQty(p.getStockQty() - ci.getQuantity());
            if (p.getStockQty() == 0) p.setAvailable(false);
            productRepo.save(p);
        }

        String orderNumber = "ZK-" + System.currentTimeMillis();
        CatalogOrder order = new CatalogOrder();
        order.setOrderNumber(orderNumber);
        order.setUserId(user.getId());
        order.setAddressSnapshot(String.format("%s (%s) — %s, %s, %s %s | %s",
                address.getRecipientName(), address.getLabel(), address.getLine1(),
                address.getCity(), address.getState(), address.getPincode(), address.getPhone()));
        order.setPaymentMethod(req.paymentMethod().toUpperCase());
        order.setPaymentStatus("COD".equalsIgnoreCase(req.paymentMethod()) ? "COD_PENDING" : "PENDING");
        order.setStatus("PLACED");
        order.setSubtotal(pricing.subtotal());
        order.setGstAmount(pricing.gstAmount());
        order.setDeliveryFee(pricing.deliveryFee());
        order.setDiscountAmount(pricing.discountAmount());
        order.setTotalAmount(pricing.totalAmount());
        order.setCouponCode(pricing.couponCode());
        order.setNotes(req.notes());

        for (CartItemDto itemDto : cartSummary.items()) {
            CatalogOrderItem oi = new CatalogOrderItem();
            oi.setOrder(order);
            oi.setProductId(itemDto.productId());
            oi.setProductName(itemDto.productName());
            oi.setVariantName(itemDto.variantName());
            oi.setAddonSummary(itemDto.addons().stream().map(AddonDto::name).collect(Collectors.joining(", ")));
            oi.setQuantity(itemDto.quantity());
            oi.setUnitPrice(itemDto.unitPrice());
            oi.setLineTotal(itemDto.lineTotal());
            order.getItems().add(oi);
        }

        if ("RAZORPAY".equalsIgnoreCase(req.paymentMethod()) && razorpayKeyId != null && !razorpayKeyId.isBlank()) {
            try {
                RazorpayClient client = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
                JSONObject rzpReq = new JSONObject();
                rzpReq.put("amount", pricing.totalAmount().multiply(new BigDecimal("100")).intValue());
                rzpReq.put("currency", "INR");
                rzpReq.put("receipt", orderNumber);
                com.razorpay.Order rzpOrder = client.orders.create(rzpReq);
                order.setRazorpayOrderId(rzpOrder.get("id"));
            } catch (Exception ex) {
                log.warn("Razorpay order creation failed, falling back to test order ID: {}", ex.getMessage());
                order.setRazorpayOrderId("order_test_" + orderNumber);
            }
        }

        order = orderRepo.save(order);
        cart.getItems().clear();
        cartRepo.save(cart);

        emailService.sendSecurityAlert(user.getEmail(), "Order Confirmed — " + orderNumber,
                "Thank you for ordering from Zaika! Total: INR " + pricing.totalAmount() + ". Track your order in My Orders.");

        return toOrderDto(order);
    }

    @Transactional
    public OrderDto verifyRazorpayPayment(User user, VerifyRazorpayRequest req) {
        CatalogOrder order = orderRepo.findByOrderNumberAndUserId(req.orderNumber(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", req.razorpayOrderId());
            options.put("razorpay_payment_id", req.razorpayPaymentId());
            options.put("razorpay_signature", req.razorpaySignature());
            boolean valid = Utils.verifyPaymentSignature(options, razorpayKeySecret);
            if (!valid) throw new BadRequestException("Invalid Razorpay payment signature.");
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception ex) {
            throw new BadRequestException("Payment signature verification failed.");
        }
        order.setPaymentStatus("PAID");
        order.setRazorpayPaymentId(req.razorpayPaymentId());
        order.setStatus("CONFIRMED");
        return toOrderDto(orderRepo.save(order));
    }

    @Transactional
    public void handleRazorpayWebhook(String payload, String signature) {
        if (razorpayWebhookSecret == null || razorpayWebhookSecret.isBlank()) return;
        String expected = CryptoUtil.hmacSha256(payload, razorpayWebhookSecret);
        if (!CryptoUtil.constantTimeEquals(expected, signature)) {
            throw new BadRequestException("Invalid webhook signature");
        }
        JSONObject json = new JSONObject(payload);
        if ("payment.captured".equals(json.optString("event"))) {
            JSONObject entity = json.getJSONObject("payload").getJSONObject("payment").getJSONObject("entity");
            String rzpOrderId = entity.optString("order_id");
            orderRepo.findByRazorpayOrderId(rzpOrderId).ifPresent(order -> {
                order.setPaymentStatus("PAID");
                order.setRazorpayPaymentId(entity.optString("id"));
                order.setStatus("CONFIRMED");
                orderRepo.save(order);
            });
        }
    }

    @Transactional(readOnly = true)
    public List<OrderDto> listOrders(Long userId) {
        return orderRepo.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toOrderDto).toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getOrder(Long userId, String orderNumber) {
        CatalogOrder order = orderRepo.findByOrderNumberAndUserId(orderNumber, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        return toOrderDto(order);
    }

    // --- Helpers ---

    private CatalogCart resolveOrCreateCart(User user, HttpServletRequest req, HttpServletResponse res) {
        if (user != null) {
            return cartRepo.findByUserId(user.getId()).orElseGet(() -> {
                CatalogCart c = new CatalogCart();
                c.setUserId(user.getId());
                return cartRepo.save(c);
            });
        }
        String guestToken = extractCookie(req, GUEST_CART_COOKIE);
        if (guestToken != null) {
            Optional<CatalogCart> existing = cartRepo.findByGuestToken(guestToken);
            if (existing.isPresent()) return existing.get();
        }
        String newToken = UUID.randomUUID().toString();
        CatalogCart c = new CatalogCart();
        c.setGuestToken(newToken);
        c = cartRepo.save(c);
        ResponseCookie cookie = ResponseCookie.from(GUEST_CART_COOKIE, newToken)
                .httpOnly(true).secure(cookieSecure).sameSite("Lax").path("/").maxAge(Duration.ofDays(14)).build();
        res.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return c;
    }

    private CartResponseDto buildCartResponse(CatalogCart cart, String couponCode) {
        List<CartItemDto> itemDtos = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalQty = 0;

        for (CatalogCartItem ci : cart.getItems()) {
            CatalogProduct p = ci.getProduct();
            BigDecimal unit = p.getPrice();
            String variantName = null;
            if (ci.getVariantId() != null) {
                Optional<CatalogVariant> vOpt = p.getVariants().stream().filter(v -> v.getId().equals(ci.getVariantId())).findFirst();
                if (vOpt.isPresent()) {
                    variantName = vOpt.get().getName();
                    unit = unit.add(vOpt.get().getPriceDelta());
                }
            }
            Set<Long> addonIds = new HashSet<>();
            if (ci.getAddonIdsCsv() != null && !ci.getAddonIdsCsv().isBlank()) {
                for (String s : ci.getAddonIdsCsv().split(",")) {
                    if (!s.isBlank()) addonIds.add(Long.parseLong(s.trim()));
                }
            }
            List<AddonDto> selectedAddons = p.getAddons().stream()
                    .filter(a -> addonIds.contains(a.getId()))
                    .map(a -> new AddonDto(a.getId(), a.getName(), a.getPrice(), a.isVeg()))
                    .toList();
            for (AddonDto a : selectedAddons) {
                unit = unit.add(a.price());
            }

            BigDecimal lineTotal = unit.multiply(BigDecimal.valueOf(ci.getQuantity())).setScale(2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(lineTotal);
            totalQty += ci.getQuantity();

            String imgUrl = p.getImages().isEmpty() ? "/images/hero/pizza.png" : p.getImages().get(0).getImageUrl();
            itemDtos.add(new CartItemDto(
                    ci.getId(), p.getId(), p.getName(), p.getSlug(), imgUrl, p.isVeg(),
                    ci.getVariantId(), variantName, selectedAddons, ci.getQuantity(), unit, lineTotal, ci.getNotes()
            ));
        }

        CatalogCoupon coupon = (couponCode != null && !couponCode.isBlank())
                ? couponRepo.findByCodeIgnoreCaseAndActiveTrue(couponCode.trim()).orElse(null)
                : null;
        PriceBreakdownDto pricing = PriceCalculator.calculate(subtotal, coupon);
        return new CartResponseDto(itemDtos, totalQty, pricing);
    }

    private ProductCardDto toCardDto(CatalogProduct p) {
        String img = p.getImages().isEmpty() ? "/images/hero/pizza.png" : p.getImages().get(0).getImageUrl();
        return new ProductCardDto(
                p.getId(), p.getName(), p.getSlug(), p.getShortDescriptor(),
                p.getCategory().getName(), p.getCategory().getSlug(),
                p.isVeg(), p.getSpiceLevel(), p.getPrice(), p.getCompareAtPrice(),
                p.getPrepTimeMin(), p.isAvailable(), p.getStockQty(),
                p.getRatingAvg(), p.getRatingCount(), img
        );
    }

    private OrderDto toOrderDto(CatalogOrder o) {
        List<OrderItemDto> items = o.getItems().stream()
                .map(i -> new OrderItemDto(i.getProductId(), i.getProductName(), i.getVariantName(),
                        i.getAddonSummary(), i.getQuantity(), i.getUnitPrice(), i.getLineTotal()))
                .toList();
        PriceBreakdownDto pricing = new PriceBreakdownDto(
                o.getSubtotal(), o.getGstAmount(), o.getDeliveryFee(), o.getDiscountAmount(), o.getTotalAmount(), o.getCouponCode());
        return new OrderDto(
                o.getId(), o.getOrderNumber(), o.getStatus(), o.getPaymentMethod(), o.getPaymentStatus(),
                o.getRazorpayOrderId(), razorpayKeyId, o.getAddressSnapshot(), pricing, o.getNotes(), o.getCreatedAt(), items
        );
    }

    private String extractCookie(HttpServletRequest req, String name) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
