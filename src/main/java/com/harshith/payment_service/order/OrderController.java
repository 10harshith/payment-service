package com.harshith.payment_service.order;

import com.harshith.payment_service.merchant.Merchant;
import com.harshith.payment_service.merchant.MerchantAuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final MerchantAuthService merchantAuthService;
    private final OrderService orderService;

    public OrderController(MerchantAuthService merchantAuthService, OrderService orderService) {
        this.merchantAuthService = merchantAuthService;
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestHeader("X-API-Key") String apiKey,
            @Valid @RequestBody CreateOrderRequest request) {

        Merchant merchant = merchantAuthService.authenticate(apiKey);       // step 1

        PaymentOrder order = orderService.createOrder(                      // steps 3–5
                merchant,
                request.merchantOrderRef(),
                request.amountMinor(),
                request.currency());

        return ResponseEntity.status(HttpStatus.CREATED)                    // step 6
                .body(OrderResponse.from(order));
    }
}