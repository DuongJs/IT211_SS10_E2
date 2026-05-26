package com.example.b2.controller;

import com.example.b2.dto.AccountRequest;
import com.example.b2.dto.OrderRequest;
import com.example.b2.dto.PaymentRequest;
import com.example.b2.dto.UserRequest;
import com.example.b2.entity.Order;
import com.example.b2.entity.User;
import com.example.b2.entity.UserAccount;
import com.example.b2.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody UserRequest userRequest) {
        return ResponseEntity.ok(storeService.createUser(userRequest));
    }

    @PostMapping("/accounts")
    public ResponseEntity<UserAccount> createAccount(@RequestBody AccountRequest accountRequest) {
        return ResponseEntity.ok(storeService.createAccount(accountRequest));
    }

    @PostMapping("/orders")
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest orderRequest) {
        return ResponseEntity.ok(storeService.createOrder(orderRequest));
    }

    @PostMapping("/payment/pay")
    public ResponseEntity<String> processPayment(@RequestBody PaymentRequest paymentRequest) {
        try {
            storeService.processPayment(paymentRequest);
            return ResponseEntity.ok("Payment processed. Check logs for details.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }
}


