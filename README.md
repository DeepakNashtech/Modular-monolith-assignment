## The Problem

`InventoryService` is directly importing `OrderValidator` from `com.bookstore.orders.internal` — a package meant to be **internal** to the `orders` module. Spring Modulith treats any sub-package named `internal` as private to its parent module, so this cross-module access violates the modular boundary and causes `modules.verify()` to fail.

## The Fix

The solution is to expose a **public API** from the `orders` module that `InventoryService` can use, keeping `OrderValidator` hidden behind it.

---

### 1. Create a public API in the `orders` module

**`com/bookstore/orders/OrderValidationService.java`**
```java
package com.bookstore.orders;

import com.bookstore.orders.internal.OrderValidator;
import org.springframework.stereotype.Service;

@Service
public class OrderValidationService {

    private final OrderValidator validator;

    public OrderValidationService(OrderValidator validator) {
        this.validator = validator;
    }

    public boolean isValid(String orderId) {
        return validator.isValid(orderId);
    }
}
```

This class lives in `com.bookstore.orders` (the **public** part of the module) and **delegates** to the internal `OrderValidator`. It's the only thing the outside world needs to know about.

---

### 2. Refactor `InventoryService` to depend on the public API

**`com/bookstore/inventory/InventoryService.java`**
```java
package com.bookstore.inventory;

import com.bookstore.orders.OrderValidationService;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final OrderValidationService orderValidationService;

    public InventoryService(OrderValidationService orderValidationService) {
        this.orderValidationService = orderValidationService;
    }

    public void processOrder(String orderId) {
        if (!orderValidationService.isValid(orderId)) {
            throw new IllegalArgumentException("Invalid order ID: " + orderId);
        }
        // inventory logic here
    }
}
```

---

### 3. `OrderValidator` stays exactly as-is (internal, hidden)

**`com/bookstore/orders/internal/OrderValidator.java`** — **no changes needed.**

```java
package com.bookstore.orders.internal;

import org.springframework.stereotype.Component;

@Component
public class OrderValidator {

    public boolean isValid(String orderId) {
        return orderId != null && !orderId.isBlank();
    }
}
```

---

## Why This Works

Here's how Spring Modulith enforces boundaries, and how each piece fits:

**`internal` is private by convention.** Spring Modulith treats `*.internal.*` packages as unexported. Any class from another module importing from `internal` directly will fail `modules.verify()` — exactly what was happening.

**The module boundary is the top-level package.** `com.bookstore.orders` is the public surface of the `orders` module. Anything directly in that package (like `OrderValidationService`) is fair game for other modules to import.

**Facade/delegation is the right pattern.** Rather than leaking `OrderValidator` outward, you expose only the *behaviour* that other modules need via a purpose-built service. This is the standard Spring Modulith approach — the internal implementation can evolve freely without breaking callers.

**The test now passes** because `InventoryService` only references `com.bookstore.orders.OrderValidationService`, which is a legitimate public type in the `orders` module.