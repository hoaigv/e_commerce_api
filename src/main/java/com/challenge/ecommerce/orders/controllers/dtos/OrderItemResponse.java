package com.challenge.ecommerce.orders.controllers.dtos;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class OrderItemResponse {
    String id;
    String variantName;
    int quantity;
    BigDecimal totalPrice;
}
