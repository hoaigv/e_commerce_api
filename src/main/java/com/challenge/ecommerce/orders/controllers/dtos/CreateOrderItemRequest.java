package com.challenge.ecommerce.orders.controllers.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateOrderItemRequest {
    @NotNull(message = "variant Id mustn't be null !")
    @NotBlank(message = "variant Id mustn't be empty")
    String variantId;

    @NotNull(message = "quantity mustn't be null !")
    @Min(value = 1, message = "quantity of item must be > 0")
    int quantity;

}
