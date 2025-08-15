package com.challenge.ecommerce.orders.controllers;

import com.challenge.ecommerce.orders.controllers.dtos.CreateOrderRequest;
import com.challenge.ecommerce.orders.controllers.dtos.DeleteOrderRequest;
import com.challenge.ecommerce.orders.controllers.dtos.OrderResponse;
import com.challenge.ecommerce.orders.service.IOrderService;
import com.challenge.ecommerce.utils.ApiResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OrderController {

    IOrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createOrder(@RequestBody @Valid CreateOrderRequest request) {
        var resp = orderService.createOrder(request);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelOrder(@PathVariable("orderId") String orderId) {
        var resp = orderService.CancelOrder(orderId);
        return ResponseEntity.ok(resp);
    }


    @PutMapping("/items/{orderItemId}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelOrderItem(@PathVariable("orderItemId") String orderItemId) {
        var resp = orderService.CancelOrderItem(orderItemId);
        return ResponseEntity.ok(resp);
    }


    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrders() {
        var resp = orderService.getOrder();
        return ResponseEntity.ok(resp);
    }


    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> deleteOrder(@RequestBody @Valid DeleteOrderRequest request) {
        var resp = orderService.deleteOrder(request);
        return ResponseEntity.ok(resp);
    }
}
