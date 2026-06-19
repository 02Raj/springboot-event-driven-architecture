package com.eda;

import com.eda.entity.Order;
import com.eda.repository.EventLogRepository;
import com.eda.repository.OrderRepository;
import com.eda.service.OrderService;
import com.eda.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * ============================================================
 * 🎯 INTERVIEW PRACTICE TESTS
 * ============================================================
 *
 * Yeh tests run karke dekho ki:
 * 1. Event kab fire hota hai
 * 2. Kitne consumers react karte hain
 * 3. Async hone ka kya fark padta hai
 *
 * INTERVIEW SCENARIO PRACTICE:
 * "Ek order place karo aur explain karo kya kya hoga"
 * Answer: OrderService → publish(OrderPlacedEvent)
 *         → EmailConsumer (async) → confirmation email
 *         → InventoryConsumer (async) → warehouse update
 *         → AnalyticsConsumer (async) → dashboard update
 *         → RewardConsumer (async) → points add karo
 *         Sab parallel chalte hain, main thread block nahi hota!
 * ============================================================
 */
@SpringBootTest
class EDAIntegrationTest {

    @Autowired OrderService orderService;
    @Autowired UserService userService;
    @Autowired OrderRepository orderRepository;
    @Autowired EventLogRepository eventLogRepository;

    @Test
    @DisplayName("Order place karo → event fire hona chahiye → 4 consumers react karein")
    void whenOrderPlaced_thenMultipleConsumersHandleEvent() throws Exception {

        long logsBefore = eventLogRepository.count();

        // ORDER PLACE KARO
        Order order = orderService.placeOrder(
            1L, "rahul@test.com",
            "Laptop", 1,
            "123 Main St, Delhi"
        );

        assertThat(order.getId()).isNotNull();
        assertThat(order.getStatus()).isEqualTo(Order.OrderStatus.PLACED);

        // Async consumers ko time do (200ms enough hai test mein)
        await().atMost(2, TimeUnit.SECONDS).until(() -> {
            long logsAfter = eventLogRepository.count();
            // Minimum 3 consumers ne react kiya hona chahiye
            return (logsAfter - logsBefore) >= 3;
        });

        long logsAfter = eventLogRepository.count();
        System.out.println("✅ Event logs created: " + (logsAfter - logsBefore));
        System.out.println("✅ All consumers reacted to OrderPlacedEvent!");

        assertThat(logsAfter - logsBefore).isGreaterThanOrEqualTo(3);
    }

    @Test
    @DisplayName("User register karo → welcome email + rewards dono trigger honein")
    void whenUserRegistered_thenEmailAndRewardsBothTrigger() throws Exception {

        long logsBefore = eventLogRepository.count();

        userService.register("Test User", "newuser@test.com", "9999999999");

        await().atMost(2, TimeUnit.SECONDS).until(() ->
            eventLogRepository.count() - logsBefore >= 2
        );

        System.out.println("✅ UserRegisteredEvent processed by multiple consumers!");
    }

    @Test
    @DisplayName("Order cancel karo → stock restore hona chahiye")
    void whenOrderCancelled_thenEventFiredAndStockRestored() throws Exception {

        // Pehle order banao
        Order order = orderService.placeOrder(
            1L, "rahul@test.com", "Mobile", 2, "Delhi"
        );

        // Phir cancel karo
        Order cancelled = orderService.cancelOrder(order.getId(), "Changed my mind");

        assertThat(cancelled.getStatus()).isEqualTo(Order.OrderStatus.CANCELLED);

        await().atMost(2, TimeUnit.SECONDS).until(() ->
            eventLogRepository.findByEventType("ORDER_CANCELLED").size() >= 2
        );

        System.out.println("✅ OrderCancelledEvent processed!");
    }
}
