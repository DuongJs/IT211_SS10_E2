package com.example.b2.service;

import com.example.b2.dto.AccountRequest;
import com.example.b2.dto.OrderRequest;
import com.example.b2.dto.PaymentRequest;
import com.example.b2.dto.UserRequest;
import com.example.b2.entity.Order;
import com.example.b2.entity.User;
import com.example.b2.entity.UserAccount;
import com.example.b2.repository.OrderRepository;
import com.example.b2.repository.UserAccountRepository;
import com.example.b2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StoreService {

    private final UserRepository userRepository;
    private final UserAccountRepository accountRepository;
    private final OrderRepository orderRepository;

    public User createUser(UserRequest req) {
        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .build();
        return userRepository.save(user);
    }

    public UserAccount createAccount(AccountRequest req) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        UserAccount account = UserAccount.builder()
                .user(user)
                .balance(req.getBalance())
                .build();
        return accountRepository.save(account);
    }

    public Order createOrder(OrderRequest req) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Order order = Order.builder()
                .user(user)
                .totalAmount(req.getTotalAmount())
                .status("PENDING")
                .build();
        return orderRepository.save(order);
    }

    @Transactional
    public void processPayment(PaymentRequest req) {
        try {
            if (req.getAmount() != null && req.getAmount() == 9999.0) {
                throw new RuntimeException("Đứt kết nối DB");
            }

            Order order = orderRepository.findById(req.getOrderId()).orElse(null);
            if (order == null) {
                log.warn("Lỗi nghiệp vụ: Không tìm thấy đơn hàng id {}", req.getOrderId());
                return;
            }

            User user = userRepository.findById(req.getUserId()).orElse(null);
            if (user == null) {
                log.warn("Lỗi nghiệp vụ: Không tìm thấy người dùng id {}", req.getUserId());
                return;
            }

            if (!order.getUser().getId().equals(user.getId())) {
                log.warn("Lỗi nghiệp vụ: Đơn hàng id {} không thuộc về người dùng id {}", req.getOrderId(), req.getUserId());
                return;
            }

            if ("PAID".equals(order.getStatus())) {
                log.warn("Lỗi nghiệp vụ: Đơn hàng id {} đã được thanh toán", req.getOrderId());
                return;
            }

            UserAccount account = accountRepository.findByUserId(req.getUserId()).orElse(null);
            if (account == null) {
                log.warn("Lỗi nghiệp vụ: Không tìm thấy tài khoản cho người dùng id {}", req.getUserId());
                return;
            }

            if (account.getBalance() < req.getAmount()) {
                log.warn("Lỗi nghiệp vụ: Tài khoản không đủ tiền thanh toán. Số dư: {}, Cần: {}", account.getBalance(), req.getAmount());
                return;
            }

            account.setBalance(account.getBalance() - req.getAmount());
            accountRepository.save(account);

            order.setStatus("PAID");
            orderRepository.save(order);

            log.info("Thanh toán thành công hợp lệ cho đơn hàng id {}, người dùng id {}. Số dư hiện tại là: {}, Số tiền đã thanh toán: {}", req.getOrderId(), req.getUserId(), account.getBalance(), req.getAmount());
        } catch (Exception e) {
            log.error("Lỗi hệ thống: " + e.getMessage(), e);
            throw e; // Trigger rollback
        }
    }
}

