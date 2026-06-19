# 🚀 Event-Driven Architecture — Spring Boot Project

---

## 🧠 CONCEPT GUIDE — Base to Advanced

### LEVEL 1: Event kya hota hai?

```
Soch lo tumhara dost tumhe message karta hai:
  "Kal match hai"

Tum is message pe react karte ho:
  → Ticket book karo
  → Friends ko batao
  → Stadium ka route dekho

Dost ko pata nahi tum kya kya karoge.
Dost sirf message bhejna jaanta hai.

YAHI HAI EVENT-DRIVEN ARCHITECTURE!
```

```
System mein:
  User ne order diya → "OrderPlaced" event
  
  OrderService (Producer) → event fire karta hai
  
  EmailService (Consumer)     → email bhejta hai
  InventoryService (Consumer) → warehouse update
  AnalyticsService (Consumer) → sales track
  RewardService (Consumer)    → points add karo
  
  OrderService ko pata nahi kaun consumers hain!
```

---

### LEVEL 2: Traditional vs Event-Driven

#### ❌ Traditional (Tight Coupling):
```java
// OrderService seedha sab call karta hai
public Order placeOrder(...) {
    Order order = save(order);
    emailService.sendConfirmation(order);        // tightly coupled
    inventoryService.updateStock(order);         // tightly coupled
    analyticsService.recordSale(order);          // tightly coupled
    rewardService.addPoints(order);              // tightly coupled
    return order;
}
// Problem: Ek service change karo → OrderService bhi change karo
// Problem: EmailService down → Order fail
// Problem: 4 services serially call → slow
```

#### ✅ Event-Driven (Loose Coupling):
```java
public Order placeOrder(...) {
    Order order = save(order);
    eventPublisher.publishEvent(new OrderPlacedEvent(order));  // sirf ek line!
    return order;
}
// Fayda: OrderService ko consumers ka pata nahi
// Fayda: Naya consumer add karo bina OrderService touch kiye
// Fayda: Consumers parallel chalte hain (fast!)
// Fayda: Ek consumer fail ho → baki chalte rehte hain
```

---

### LEVEL 3: Spring Ka Event System

```
ApplicationEvent          ← Sab events iska subclass
    ↑
DomainEvent               ← Humara base (eventId, timestamp, type)
    ↑
OrderPlacedEvent          ← Actual event with business data

ApplicationEventPublisher ← Yeh inject karo publish karne ke liye
@EventListener            ← Yeh lagao consume karne ke liye
```

---

### LEVEL 4: @EventListener Ke Types

```java
// TYPE 1: Simple (Synchronous — same thread)
@EventListener
public void handle(OrderPlacedEvent event) { ... }

// TYPE 2: Async (Alag thread — non-blocking) ← BETTER
@Async
@EventListener
public void handle(OrderPlacedEvent event) { ... }

// TYPE 3: TransactionalEventListener ← PRODUCTION BEST PRACTICE
@Async
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
public void handle(OrderPlacedEvent event) { ... }
// SIRF tab fire hoga jab DB transaction commit ho
// Prevents: "email gaya lekin order save nahi hua" bug
```

---

### LEVEL 5: Real World Flow

```
User: POST /api/orders

1. OrderController → OrderService.placeOrder()
2. OrderService:
   a. Product stock check
   b. Stock kam karo
   c. Order DB mein save karo
   d. eventPublisher.publishEvent(OrderPlacedEvent)  ← Fire!
   e. Return order to user  ← User ko turant response milta hai

3. ASYNC (parallel, alag threads mein):
   a. EmailConsumer → confirmation email
   b. InventoryConsumer → warehouse update
   c. AnalyticsConsumer → dashboard update
   d. RewardConsumer → points add karo

User ko wait nahi karna! ⚡
```

---

## 📁 Project Structure

```
src/main/java/com/eda/
│
├── EdaApplication.java                  ← @EnableAsync zaroori hai!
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

### Step 1: Products create karo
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

### Step 2: User register karo
```bash
POST http://localhost:8080/api/users/register
{
  "name": "Rahul Sharma",
  "email": "rahul@test.com",
  "phone": "9876543210"
}
# DEKHO CONSOLE: welcome email + reward points event fire hoga!
```

### Step 3: Order place karo
```bash
POST http://localhost:8080/api/orders
{
  "userId": 1,
  "userEmail": "rahul@test.com",
  "productName": "Laptop",
  "quantity": 1,
  "deliveryAddress": "123 Main St, Delhi"
}
# DEKHO CONSOLE: 4 async consumers parallel chalenge!
```

### Step 4: Event log dekho
```bash
GET http://localhost:8080/api/events/log
# Har event ka record dikhai dega — kaun kaun ne process kiya
```

### Step 5: Order cancel karo
```bash
POST http://localhost:8080/api/orders/1/cancel
{
  "reason": "Changed my mind"
}
# OrderCancelledEvent fire hoga
```

---

## 🎯 TOP INTERVIEW QUESTIONS

### Q1: EDA kya hai? Simple mein batao.
**A:** EDA ek architecture pattern hai jahan components directly ek doosre ko call nahi karte. Ek "event" fire hota hai (kuch hua), aur jo bhi interested ho wo react kare. Producer aur Consumer loosely coupled hote hain — unhe ek doosre ka pata nahi.

---

### Q2: @EventListener vs @TransactionalEventListener?
**A:**
- `@EventListener` = turant fire hota hai, transaction ke andar
- `@TransactionalEventListener(AFTER_COMMIT)` = sirf DB commit ke BAAD fire hota hai

**Why matters**: Bina `@TransactionalEventListener` ke:
> Email gaya "Order confirmed!" lekin DB exception ki wajah se order rollback ho gaya.
> Customer ko email mila lekin order hai hi nahi! ❌

`@TransactionalEventListener` use karo → email sirf tab jab order successfully save ho. ✅

---

### Q3: Async events kyun use karte hain?
**A:** Agar synchronous use karo:
- Email bhejne mein 2 seconds lage → user 2 seconds wait kare
- 4 consumers hain → 8 seconds user wait kare!
  
`@Async` se:
- Sab consumers alag threads mein parallel chalte hain
- User ko turant response milta hai
- System fast aur scalable rehta hai

---

### Q4: EDA ke disadvantages kya hain?
**A:** Honest answer important hai!
1. **Debugging hard** — event chain track karna mushkil
2. **Eventual consistency** — sab instantly update nahi hota
3. **Testing complex** — async behavior test karna tricky
4. **Message loss** — consumer fail ho to event kho sakta hai (solution: dead letter queue)
5. **Ordering guarantee nahi** — events out of order aa sakte hain (Kafka partitions se fix)

---

### Q5: Monolith mein Spring Events vs Microservices mein Kafka?
**A:**
- **Spring ApplicationEvent** = Ek hi application ke andar (in-memory, same JVM)
- **Kafka/RabbitMQ** = Alag microservices ke beech (network, persistent, scalable)

Agar ek Spring Boot app hai → Spring Events
Agar multiple services hain → Kafka/RabbitMQ/SQS

---

### Q6: Consumer fail ho jaye to kya hoga?
**A:** Important question!
- Spring Events mein: exception catch karo, log karo, retry nahi hoga automatically
- **Solution**: Dead Letter Queue (DLQ) — failed events store karo, baad mein retry karo
- Kafka mein: retry policy, DLQ built-in support hai

Is project mein: `eventLogService.logFailure()` se track karte hain

---

### Q7: Event Sourcing kya hai?
**A:** Har event ko database mein store karo (audit trail).
- Poora history rehta hai — "kya kya hua"
- System kisi bhi state mein replay karke ja sakta hai
- Debugging easy — "yeh bug kab se hai?"
- Is project mein: `EventLog` entity yahi kaam karti hai

---

### Q8: Multiple consumers ek event pe — order guaranteed hai?
**A:** Nahi! Spring mein aur Kafka mein bhi generally nahi.
- `@Async` consumers parallel chalte hain
- Kaun pehle complete karega — pata nahi
- Agar order chahiye → synchronous karo ya choreography pattern use karo

---

## 🏋️ PRACTICE SCENARIOS (Khud Try Karo!)

### Scenario 1 (Easy): Naya consumer add karo
**Task**: SMS service add karo jo order place hone pe SMS bheje
**Hint**: Naya `@Component` class banao, `@EventListener` lagao `OrderPlacedEvent` pe
**Rule**: OrderService ko BILKUL mat chhuo!

### Scenario 2 (Medium): Payment event add karo
**Task**: `PaymentProcessedEvent` already exist karta hai (DomainEventFactory mein)
Add karo payment processing flow:
- `PaymentController.java` → simulate payment
- `PaymentConsumer.java` → order status update + email

### Scenario 3 (Hard): Event replay implement karo
**Task**: `/api/events/replay/{eventId}` endpoint banao
Jo kisi bhi purane event ko dobara fire kare (EventLog se read karke)

### Scenario 4 (Interview-style): Explain karo
Without code dekhke explain karo — jab user order place karta hai,
step by step kya hota hai? Kaun kaun sa thread mein? Kab email bhejta hai?

---

*Java 17 | Spring Boot 3.2 | H2 | Lombok | Spring Application Events*
*No Kafka/RabbitMQ needed — Pure Spring for learning!*
