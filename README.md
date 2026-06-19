# 🚀 Event-Driven Architecture — Spring Boot Project

---

## 🧠 CONCEPT GUIDE — Base to Advanced

### LEVEL 1: What is an Event?

```
Imagine your friend sends you a message:
  "There is a match tomorrow"

You react to this message:
  → Book a ticket
  → Tell your friends
  → Find the route to the stadium

Your friend has no idea what you will do.
Your friend only knows how to send the message.

THIS IS EVENT-DRIVEN ARCHITECTURE!
```

```
In a system:
  User places an order → "OrderPlaced" event
  
  OrderService (Producer) → Fires the event
  
  EmailService (Consumer)     → Sends an email
  InventoryService (Consumer) → Updates warehouse stock
  AnalyticsService (Consumer) → Tracks sales metrics
  RewardService (Consumer)    → Adds reward points
  
  OrderService does not know who the consumers are!
```

---

### LEVEL 2: Traditional vs Event-Driven

#### ❌ Traditional (Tight Coupling):
```java
// OrderService calls everything directly
public Order placeOrder(...) {
    Order order = save(order);
    emailService.sendConfirmation(order);        // tightly coupled
    inventoryService.updateStock(order);         // tightly coupled
    analyticsService.recordSale(order);          // tightly coupled
    rewardService.addPoints(order);              // tightly coupled
    return order;
}
// Problem: Change one service -> OrderService has to be changed too
// Problem: If EmailService is down -> Order placement fails
// Problem: 4 services are called serially -> slow execution
```

#### ✅ Event-Driven (Loose Coupling):
```java
public Order placeOrder(...) {
    Order order = save(order);
    eventPublisher.publishEvent(new OrderPlacedEvent(order));  // just a single line!
    return order;
}
// Benefit: OrderService does not know about the consumers
// Benefit: Add a new consumer without touching OrderService
// Benefit: Consumers execute in parallel (fast!)
// Benefit: If one consumer fails -> others continue executing
```

---

### LEVEL 3: Spring's Event System

```
ApplicationEvent          ← All events are subclasses of this
    ↑
DomainEvent               ← Our base class (eventId, timestamp, type)
    ↑
OrderPlacedEvent          ← Actual event with business data

ApplicationEventPublisher ← Inject this to publish events
@EventListener            ← Annotate with this to consume events
```

---

### LEVEL 4: @EventListener Types

```java
// TYPE 1: Simple (Synchronous — same thread)
@EventListener
public void handle(OrderPlacedEvent event) { ... }

// TYPE 2: Async (Separate thread — non-blocking) ← BETTER
@Async
@EventListener
public void handle(OrderPlacedEvent event) { ... }

// TYPE 3: TransactionalEventListener ← PRODUCTION BEST PRACTICE
@Async
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
public void handle(OrderPlacedEvent event) { ... }
// Fires ONLY when the DB transaction commits successfully
// Prevents: "email sent but order not saved" bug
```

---

### LEVEL 5: Real World Flow

```
User: POST /api/orders

1. OrderController → OrderService.placeOrder()
2. OrderService:
   a. Product stock check
   b. Reduce stock
   c. Save Order in DB
   d. eventPublisher.publishEvent(OrderPlacedEvent)  ← Fire!
   e. Return order to user  ← User gets an instant response

3. ASYNC (parallel, in separate threads):
   a. EmailConsumer → sends confirmation email
   b. InventoryConsumer → updates warehouse stock
   c. AnalyticsConsumer → updates dashboard metrics
   d. RewardConsumer → adds reward points

The user doesn't have to wait! ⚡
```

---

## 📁 Project Structure

```
src/main/java/com/eda/
│
├── EdaApplication.java                  ← @EnableAsync is required!
│
├── event/
│   ├── DomainEvent.java                ← ⭐ Base event class
│   └── DomainEventFactory.java         ← ⭐ All events + Factory
│
├── consumer/
│   ├── EmailNotificationConsumer.java   ← ⭐ @TransactionalEventListener demo
│   └── InventoryConsumer.java           ← + AnalyticsConsumer + RewardConsumer
│
├── service/
│   ├── OrderService.java               ← ⭐ Main Producer (eventPublisher.publishEvent)
│   ├── UserService.java
│   └── EventLogService.java
│
├── controller/
│   └── OrderController.java            ← + UserController + ProductController
│
├── entity/
│   ├── Order.java
│   ├── Product.java
│   ├── AppUser.java
│   └── EventLog.java                   ← Event sourcing pattern
│
└── config/
    ├── AsyncConfig.java                ← Thread pool config
    └── DataInitializer.java
```

---

## 🧪 API Testing (Postman / cURL)

### Step 1: Create Products
```bash
# Laptop
POST http://localhost:8080/api/products
{
  "name": "Laptop",
  "price": 75000,
  "stock": 10,
  "threshold": 3
}

# Mobile
POST http://localhost:8080/api/products
{
  "name": "Mobile",
  "price": 25000,
  "stock": 5,
  "threshold": 2
}
```

### Step 2: Register User
```bash
POST http://localhost:8080/api/users/register
{
  "name": "Rahul Sharma",
  "email": "rahul@test.com",
  "phone": "9876543210"
}
# CHECK CONSOLE: Welcome email + reward points event will fire!
```

### Step 3: Place Order
```bash
POST http://localhost:8080/api/orders
{
  "userId": 1,
  "userEmail": "rahul@test.com",
  "productName": "Laptop",
  "quantity": 1,
  "deliveryAddress": "123 Main St, Delhi"
}
# CHECK CONSOLE: Async consumers will execute in parallel!
```

### Step 4: View Event Log
```bash
GET http://localhost:8080/api/events/log
# Record of every event will be shown — who processed it
```

### Step 5: Cancel Order
```bash
POST http://localhost:8080/api/orders/1/cancel
{
  "reason": "Changed my mind"
}
# OrderCancelledEvent will be fired
```

---

## 🎯 TOP INTERVIEW QUESTIONS

### Q1: What is EDA? Explain simply.
**A:** EDA is an architectural pattern where components do not call each other directly. Instead, an "event" is fired (something happened), and whoever is interested reacts to it. Producer and Consumer are loosely coupled — they don't know about each other.

---

### Q2: @EventListener vs @TransactionalEventListener?
**A:**
- `@EventListener` = Fires immediately, inside the transaction.
- `@TransactionalEventListener(AFTER_COMMIT)` = Fires only AFTER the DB transaction commits successfully.

**Why it matters**: Without `@TransactionalEventListener`:
> The email is sent: "Order confirmed!" but due to a database exception, the order transaction rolls back.
> The customer receives an email but the order does not exist in the database! ❌

Use `@TransactionalEventListener` -> email is sent only when the order is successfully saved. ✅

---

### Q3: Why do we use Async events?
**A:** If we use synchronous execution:
- Sending an email takes 2 seconds -> the user waits 2 seconds.
- With 4 consumers -> the user has to wait 8 seconds!
  
With `@Async`:
- All consumers run in parallel on separate threads.
- The user receives an instant response.
- The system remains fast and scalable.

---

### Q4: What are the disadvantages of EDA?
**A:** An honest answer is important!
1. **Debugging is hard** — tracking the event chain can be difficult.
2. **Eventual consistency** — everything is not updated instantly.
3. **Testing is complex** — testing async behavior is tricky.
4. **Message loss** — if a consumer fails, the event might be lost (solution: dead letter queues).
5. **No ordering guarantee** — events can arrive out of order (can be resolved using Kafka partitions).

---

### Q5: Spring Events in a Monolith vs Kafka in Microservices?
**A:**
- **Spring ApplicationEvent** = Inside a single application (in-memory, same JVM).
- **Kafka/RabbitMQ** = Between different microservices (across network, persistent, scalable).

If it's a single Spring Boot app -> Spring Events.
If there are multiple microservices -> Kafka/RabbitMQ/SQS.

---

### Q6: What happens if a consumer fails?
**A:** Important question!
- With Spring Events: Catch the exception, log it, but it won't retry automatically.
- **Solution**: Dead Letter Queue (DLQ) — store failed events and retry later.
- With Kafka: Retry policy and DLQ support are built-in.

In this project: We track failures using `eventLogService.logFailure()`.

---

### Q7: What is Event Sourcing?
**A:** Store every event in the database (audit trail).
- Maintains a complete history of "what happened".
- The system can go back to any past state by replaying events.
- Easy debugging — "when did this bug start occurring?".
- In this project: `EventLog` entity does exactly this.

---

### Q8: Multiple consumers on a single event — is the order guaranteed?
**A:** No! Generally not in Spring or Kafka.
- `@Async` consumers run in parallel.
- Who completes first is non-deterministic.
- If order is required -> run synchronously or use the choreography pattern.

---

## 🏋️ PRACTICE SCENARIOS (Try it yourself!)

### Scenario 1 (Easy): Add a new consumer
**Task**: Add an SMS service that sends an SMS when an order is placed.
**Hint**: Create a new `@Component` class, add `@EventListener` for `OrderPlacedEvent`.
**Rule**: Do NOT touch OrderService at all!

### Scenario 2 (Medium): Add a payment event
**Task**: `PaymentProcessedEvent` already exists in `DomainEventFactory`.
Add payment processing flow:
- `PaymentController.java` → simulate payment
- `PaymentConsumer.java` → order status update + email

### Scenario 3 (Hard): Implement event replay
**Task**: Create a `/api/events/replay/{eventId}` endpoint.
Which re-fires any old event by reading it from `EventLog`.

### Scenario 4 (Interview-style): Explain the flow
Explain without looking at the code — when a user places an order, what happens step by step? Which threads are used? When is the email sent?

---

*Java 17 | Spring Boot 3.2 | H2 | Lombok | Spring Application Events*
*No Kafka/RabbitMQ needed — Pure Spring for learning!*
