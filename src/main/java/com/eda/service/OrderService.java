package com.eda.service;

import com.eda.entity.Order;
import com.eda.entity.Product;
import com.eda.event.DomainEventFactory;
import com.eda.repository.EventLogRepository;
import com.eda.repository.OrderRepository;
import com.eda.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * ============================================================
 * 🏭 ORDER SERVICE — MAIN PRODUCER (EVENT PUBLISHER)
 * ============================================================
 *
 * This SERVICE PUBLISHES (fires) events.
 * It is called "Producer" in EDA.
 *
 * KEY INJECTION:
 * ApplicationEventPublisher — Spring's built-in event bus
 * Inject it -> publish events -> done!
 *
 * INTERVIEW POINT 💡:
 * Q: "ApplicationEventPublisher vs ApplicationContext.publishEvent?"
 * A: Both do the same job, but
 *    injecting ApplicationEventPublisher is a better practice:
 *    → Loose coupling (does not depend on ApplicationContext)
 *    → Easier to mock in tests
 *    → Single Responsibility is maintained
 *
 * Q: "What happens if we publish an event inside a @Transactional method?"
 * A: The event is fired IMMEDIATELY, calling the consumers.
 *    If the transaction rolls back, the event has already been fired!
 *    Solution: Use @TransactionalEventListener
 *    (see EmailNotificationConsumer)
 * ============================================================
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    // ⭐ STAR of EDA — inject this to publish events
    private final ApplicationEventPublisher eventPublisher;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    // ============================================================
    // PLACE ORDER — Main business flow
    // ============================================================
    @Transactional
    public Order placeOrder(Long userId, String userEmail,
                            String productName, Integer quantity,
                            String deliveryAddress) {

        log.info("📦 Placing order for user={}, product={}, qty={}",
                userId, productName, quantity);

        // 1. Find product and check stock
        Product product = productRepository.findByName(productName)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productName));

        if (product.getStock() < quantity) {
            throw new RuntimeException(
                "Insufficient stock! Available: " + product.getStock() +
                ", Requested: " + quantity
            );
        }

        // 2. Reduce stock
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        // 3. Save order to DB
        BigDecimal totalAmount = product.getPrice()
                .multiply(BigDecimal.valueOf(quantity));

        Order order = Order.builder()
                .userId(userId)
                .userEmail(userEmail)
                .productName(productName)
                .quantity(quantity)
                .totalAmount(totalAmount)
                .deliveryAddress(deliveryAddress)
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("✅ Order saved with id={}", savedOrder.getId());

        // ============================================================
        // 4. 🔥 PUBLISH EVENT!
        //    This one line is extremely powerful!
        //    All consumers will automatically be triggered
        //    The producer doesn't know who is listening
        // ============================================================
        eventPublisher.publishEvent(
            DomainEventFactory.orderPlaced(
                this,
                savedOrder.getId(),
                userId,
                userEmail,
                productName,
                quantity,
                totalAmount,
                deliveryAddress
            )
        );

        // 5. Low stock check — fire a separate event
        if (product.getStock() <= product.getLowStockThreshold()) {
            log.warn("⚠️ Low stock alert for product={}", productName);
            eventPublisher.publishEvent(
                DomainEventFactory.lowStockAlert(
                    this,
                    product.getId(),
                    product.getName(),
                    product.getStock(),
                    product.getLowStockThreshold()
                )
            );
        }

        return savedOrder;
    }

    // ============================================================
    // CANCEL ORDER
    // ============================================================
    @Transactional
    public Order cancelOrder(Long orderId, String reason) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new RuntimeException("Order already cancelled!");
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);

        // Restore stock
        productRepository.findByName(order.getProductName()).ifPresent(p -> {
            p.setStock(p.getStock() + order.getQuantity());
            productRepository.save(p);
        });

        // 🔥 Publish cancellation event
        eventPublisher.publishEvent(
            DomainEventFactory.orderCancelled(
                this,
                orderId,
                order.getUserId(),
                order.getUserEmail(),
                reason,
                order.getTotalAmount()
            )
        );

        return order;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }
}
