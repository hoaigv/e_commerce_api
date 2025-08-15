package com.challenge.ecommerce.orders.service;

import com.challenge.ecommerce.orders.controllers.dtos.CreateOrderItemRequest;
import com.challenge.ecommerce.orders.controllers.dtos.CreateOrderRequest;
import com.challenge.ecommerce.orders.controllers.dtos.DeleteOrderRequest;
import com.challenge.ecommerce.orders.controllers.dtos.OrderResponse;
import com.challenge.ecommerce.utils.ApiResponse;

import java.util.List;

public interface IOrderService {
    ApiResponse<Void> createOrder(CreateOrderRequest request);


    ApiResponse<Void> CancelOrder(String orderId);

    ApiResponse<Void> CancelOrderItem(String orderItemId);

    ApiResponse<List<OrderResponse>> getOrder();

    ApiResponse<Void> deleteOrder(DeleteOrderRequest request);
}
