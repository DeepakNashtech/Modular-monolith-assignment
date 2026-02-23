package com.example.bookstore.orders;

import com.example.bookstore.orders.internal.OrderValidator;
import org.springframework.stereotype.Service;

@Service
public class OrderValidationService {
    private final OrderValidator validator;

    public OrderValidationService(OrderValidator validator) {
        this.validator = validator;
    }

    public boolean isValid(String orderId) {
        return  validator.isValid(orderId);
    }
}
