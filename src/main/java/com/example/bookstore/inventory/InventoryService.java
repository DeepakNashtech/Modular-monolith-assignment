package com.example.bookstore.inventory;

import com.example.bookstore.orders.OrderValidationService;
import com.example.bookstore.orders.internal.OrderValidator;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final OrderValidationService orderValidationService;

    public  InventoryService(OrderValidationService orderValidationService) {
        this.orderValidationService = orderValidationService;
    }

    public  void processOrder(String orderId) {
        if(!orderValidationService.isValid(orderId)) {
            throw new IllegalArgumentException("Invalid order ID: " + orderId);
        }
    }
}
