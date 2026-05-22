// ============================================================
// ProductService.java
// ============================================================
package com.ecommerce.service;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public Page<Product> getAllActiveProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
    }

    public Page<Product> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchProducts(keyword, pageable);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryAndActiveTrue(category);
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product existing = getProductById(id);
        existing.setName(updatedProduct.getName());
        existing.setDescription(updatedProduct.getDescription());
        existing.setPrice(updatedProduct.getPrice());
        existing.setStock(updatedProduct.getStock());
        existing.setCategory(updatedProduct.getCategory());
        existing.setImageUrl(updatedProduct.getImageUrl());
        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        product.setActive(false);   // soft delete
        productRepository.save(product);
    }

    public void reduceStock(Long productId, int quantity) {
        Product product = getProductById(productId);
        if (product.getStock() < quantity)
            throw new IllegalStateException("Insufficient stock for: " + product.getName());
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
    }
}


// ============================================================
// CartService.java
// ============================================================
package com.ecommerce.service;

import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    @Autowired private CartRepository cartRepository;
    @Autowired private CartItemRepository cartItemRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;

    public Cart getCart(String username) {
        User user = getUser(username);
        return cartRepository.findByUser(user)
            .orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));
    }

    public Cart addItem(String username, Long productId, int quantity) {
        Cart cart = getCart(username);
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new EntityNotFoundException("Product not found"));

        if (product.getStock() < quantity)
            throw new IllegalStateException("Not enough stock");

        cartItemRepository.findByCartAndProduct(cart, product).ifPresentOrElse(
            item -> item.setQuantity(item.getQuantity() + quantity),
            () -> {
                CartItem newItem = CartItem.builder()
                    .cart(cart).product(product).quantity(quantity).build();
                cart.getItems().add(newItem);
            }
        );
        return cartRepository.save(cart);
    }

    public Cart updateItem(String username, Long itemId, int quantity) {
        Cart cart = getCart(username);
        CartItem item = cartItemRepository.findById(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Cart item not found"));

        if (quantity <= 0) {
            cart.getItems().remove(item);
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
        }
        return cartRepository.save(cart);
    }

    public Cart removeItem(String username, Long itemId) {
        Cart cart = getCart(username);
        CartItem item = cartItemRepository.findById(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Cart item not found"));
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        return cartRepository.save(cart);
    }

    public void clearCart(String username) {
        Cart cart = getCart(username);
        cartItemRepository.deleteByCart(cart);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }
}


// ============================================================
// OrderService.java
// ============================================================
package com.ecommerce.service;

import com.ecommerce.dto.CheckoutRequest;
import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    @Autowired private OrderRepository orderRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private CartService cartService;
    @Autowired private ProductService productService;

    public Order checkout(String username, CheckoutRequest req) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Cart cart = cartService.getCart(username);
        if (cart.getItems().isEmpty())
            throw new IllegalStateException("Cart is empty");

        Order order = Order.builder()
            .user(user)
            .shippingAddress(req.getShippingAddress())
            .paymentMethod(req.getPaymentMethod())
            .build();

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                .product(cartItem.getProduct())
                .quantity(cartItem.getQuantity())
                .unitPrice(cartItem.getProduct().getPrice())
                .build();
            order.addItem(orderItem);
            productService.reduceStock(cartItem.getProduct().getId(), cartItem.getQuantity());
            total = total.add(orderItem.getSubtotal());
        }

        order.setTotalAmount(total);
        order.setStatus(Order.OrderStatus.CONFIRMED);
        Order saved = orderRepository.save(order);

        cartService.clearCart(username);
        return saved;
    }

    public List<Order> getOrdersByUser(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Order getOrderById(String username, Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new EntityNotFoundException("Order not found"));
        if (!order.getUser().getUsername().equals(username))
            throw new SecurityException("Access denied");
        return order;
    }

    public List<Order> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return orderRepository.findAllByOrderByCreatedAtDesc(pageable).getContent();
    }

    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new EntityNotFoundException("Order not found"));
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
