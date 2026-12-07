package com.foodapp.cart.service;

import com.foodapp.auth.entity.User;
import com.foodapp.auth.repository.UserRepository;
import com.foodapp.cart.dto.CartItemResponse;
import com.foodapp.cart.dto.CartResponse;
import com.foodapp.cart.entity.CartItem;
import com.foodapp.cart.repository.CartItemRepository;
import com.foodapp.common.exception.BadRequestException;
import com.foodapp.common.exception.ResourceNotFoundException;
import com.foodapp.product.entity.Product;
import com.foodapp.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    public static final BigDecimal SHIPPING_THRESHOLD = new BigDecimal("499.00");
    public static final BigDecimal SHIPPING_COST = new BigDecimal("40.00");

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartServiceImpl(CartItemRepository cartItemRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    @Override
    public void addToCart(String username, Long productId) {
        User user = getUser(username);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        if (!product.getActive()) {
            throw new BadRequestException("Product is currently unavailable");
        }

        CartItem item = cartItemRepository.findByUserIdAndProductId(user.getId(), product.getId())
                .orElse(new CartItem(user, product, 0));

        int newQty = item.getQuantity() + 1;
        if (newQty > product.getStock()) {
            throw new BadRequestException("Cannot add more. Stock limit reached: " + product.getStock());
        }

        item.setQuantity(newQty);
        cartItemRepository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(String username) {
        User user = getUser(username);
        List<CartItem> items = cartItemRepository.findByUserId(user.getId());

        List<CartItemResponse> itemDtos = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        int totalProducts = 0;

        for (CartItem ci : items) {
            Product p = ci.getProduct();
            BigDecimal unitPrice = p.getPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(ci.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(itemTotal);
            totalProducts += ci.getQuantity();

            String firstImg = (p.getImages() != null && !p.getImages().isEmpty())
                    ? p.getImages().get(0).getImageUrl()
                    : "/images/food-placeholder.svg";

            itemDtos.add(new CartItemResponse(
                    p.getId(),
                    p.getName(),
                    firstImg,
                    unitPrice,
                    ci.getQuantity(),
                    itemTotal
            ));
        }

        BigDecimal shipping = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (totalProducts > 0 && subtotal.compareTo(SHIPPING_THRESHOLD) < 0) {
            shipping = SHIPPING_COST.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal total = subtotal.add(shipping).setScale(2, RoundingMode.HALF_UP);

        return new CartResponse(itemDtos, subtotal, shipping, totalProducts, total);
    }

    @Override
    public void updateQuantity(String username, Long productId, Integer quantity) {
        User user = getUser(username);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        if (quantity <= 0) {
            cartItemRepository.deleteByUserIdAndProductId(user.getId(), product.getId());
            return;
        }

        if (quantity > product.getStock()) {
            throw new BadRequestException("Requested quantity exceeds stock: " + product.getStock());
        }

        CartItem item = cartItemRepository.findByUserIdAndProductId(user.getId(), product.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Item not found in your cart"));

        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    @Override
    public void removeFromCart(String username, Long productId) {
        User user = getUser(username);
        cartItemRepository.deleteByUserIdAndProductId(user.getId(), productId);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getCartCount(String username) {
        User user = getUser(username);
        return cartItemRepository.sumQuantityByUserId(user.getId());
    }
}
