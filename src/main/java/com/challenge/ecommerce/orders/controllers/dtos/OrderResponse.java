package com.challenge.ecommerce.orders.controllers.dtos;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class OrderResponse {
    String orderId;
    String address;
    String guidePosition;
    BigDecimal totalPrice;
    List<OrderItemResponse> orderItems;
    LocalDateTime createdAt;
}
