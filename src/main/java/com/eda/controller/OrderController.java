package com.eda.controller;

import com.eda.entity.AppUser;
import com.eda.entity.EventLog;
import com.eda.entity.Order;
import com.eda.entity.Product;
import com.eda.service.EventLogService;
import com.eda.service.OrderService;
import com.eda.service.ProductService;
import com.eda.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// ============================================================
// ORDER CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/orders
     * Place Order -> OrderPlacedEvent will be fired
     * Consumers will react immediately (async)
     */
    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody Map<String, Object> body) {
        Order order = orderService.placeOrder(
            Long.parseLong(body.get("userId").toString()),
            body.get("userEmail").toString(),
            body.get("productName").toString(),
            Integer.parseInt(body.get("quantity").toString()),
            body.get("deliveryAddress").toString()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    /**
     * POST /api/orders/{id}/cancel
     * Cancel Order -> OrderCancelledEvent will be fired
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.getOrDefault("reason", "Customer request") : "Customer request";
        return ResponseEntity.ok(orderService.cancelOrder(id, reason));
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }
}


// ============================================================
// USER CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
class UserController {

    private final UserService userService;

    /**
     * POST /api/users/register
     * Register User -> UserRegisteredEvent will be fired
     * Both Email + Rewards consumers will react
     */
    @PostMapping("/register")
    public ResponseEntity<AppUser> register(@RequestBody Map<String, String> body) {
        AppUser user = userService.register(
            body.get("name"),
            body.get("email"),
            body.get("phone")
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
}


// ============================================================
// PRODUCT CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Map<String, Object> body) {
        Product p = productService.createProduct(
            body.get("name").toString(),
            new BigDecimal(body.get("price").toString()),
            Integer.parseInt(body.get("stock").toString()),
            body.containsKey("threshold")
                ? Integer.parseInt(body.get("threshold").toString())
                : 5
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(p);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAll() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
}


// ============================================================
// EVENT LOG CONTROLLER — Event history dekho
// ============================================================
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
class EventLogController {

    private final EventLogService eventLogService;

    /**
     * GET /api/events/log
     * See how many events were fired and which consumers processed them
     */
    @GetMapping("/log")
    public ResponseEntity<List<EventLog>> getEventLog() {
        return ResponseEntity.ok(eventLogService.getAllLogs());
    }
}
