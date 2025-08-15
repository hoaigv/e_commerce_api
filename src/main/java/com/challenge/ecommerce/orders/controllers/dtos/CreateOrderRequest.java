package com.challenge.ecommerce.orders.controllers.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateOrderRequest {

    @NotNull(message = "payment method mustn't be not null !")
    @Pattern(regexp = "CREDIT_CARD|PAYPAL|CASH_ON_DELIVERY",
            message = "Payment method must be CREDIT_CARD, PAYPAL or CASH_ON_DELIVERY")
    String payment_method;

    @NotNull(message = "Delivery Address Id mustn't be null !")
    @NotBlank(message = "Delivery Address Id mustn't be empty")
    String addressId;

    @NotNull(message = "Items must not be null")
    @NotEmpty(message = "Items must not be empty")
    @Valid
    List<CreateOrderItemRequest> items;
}
