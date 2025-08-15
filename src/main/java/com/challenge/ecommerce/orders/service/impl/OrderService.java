package com.challenge.ecommerce.orders.service.impl;

import com.challenge.ecommerce.exceptionHandlers.CustomRuntimeException;
import com.challenge.ecommerce.exceptionHandlers.ErrorCode;
import com.challenge.ecommerce.orders.controllers.dtos.*;
import com.challenge.ecommerce.orders.models.OrderEntity;
import com.challenge.ecommerce.orders.models.OrderItemEntity;
import com.challenge.ecommerce.orders.repository.OrderItemRepository;
import com.challenge.ecommerce.orders.repository.OrderRepository;
import com.challenge.ecommerce.orders.service.IOrderService;
import com.challenge.ecommerce.products.models.VariantEntity;
import com.challenge.ecommerce.products.repositories.VariantRepository;
import com.challenge.ecommerce.users.repositories.UserDeliveryAddressRepository;
import com.challenge.ecommerce.users.repositories.UserRepository;
import com.challenge.ecommerce.utils.ApiResponse;
import com.challenge.ecommerce.utils.AuthUtils;
import com.challenge.ecommerce.utils.enums.OrderStatus;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OrderService implements IOrderService {
    OrderRepository orderRepository;
    OrderItemRepository orderItemRepository;
    VariantRepository variantRepository;
    UserRepository userRepository;
    UserDeliveryAddressRepository userDeliveryAddressRepository;

    @Override
    @Transactional
    public ApiResponse<Void> createOrder(CreateOrderRequest request) {


        var user = userRepository.findByEmailAndNotDeleted(AuthUtils.getUserCurrent())
                .orElseThrow(() -> new CustomRuntimeException(ErrorCode.USER_NOT_FOUND));
        var address = userDeliveryAddressRepository.findDeliveryAddressActive(request.getAddressId())
                .orElseThrow(() -> new CustomRuntimeException(ErrorCode.ADDRESS_NOT_FOUND));
        var order = OrderEntity.builder()
                .orderItems(new HashSet<>())
                .user(user)
                .deliveryAddress(address)
                .status(OrderStatus.PENDING)
                .build();
        var orderEntity = orderRepository.save(order);
        var orderItem = request.getItems().stream().map(
                item -> {

                    var variant = variantRepository.findByIdAndDeletedAtIsNull(item.getVariantId())
                            .orElseThrow(() -> new CustomRuntimeException(ErrorCode.VARIANT_NOT_FOUND));
                    if (variant.getStock_quantity() < item.getQuantity())
                        throw new CustomRuntimeException(ErrorCode.VARIANT_QUANTITY_INSUFFICIENT);
                    variant.setStock_quantity(variant.getStock_quantity() - item.getQuantity());
                    variantRepository.save(variant);
                    var total_price = variant.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return OrderItemEntity.builder().order(orderEntity)
                            .quantity(item.getQuantity())
                            .item_total_price(total_price)
                            .variant(variant)
                            .build();
                }
        ).collect(Collectors.toSet());
        orderEntity.setOrderItems(orderItem);
        orderRepository.save(orderEntity);
        return ApiResponse.<Void>builder()
                .message("Order created")
                .build();
    }


    @Override
    @Transactional
    public ApiResponse<Void> CancelOrderItem(String orderItemId) {

        Specification<OrderEntity> spec = Specification.where(
                (root, query, cb) -> cb.equal(root.get("order_item_id"), orderItemId)
        );
        spec.and((root, query, cb) -> cb.isNull(root.get("deletedAt")));
        var order = orderRepository.findOne(spec).orElseThrow(() -> new CustomRuntimeException(ErrorCode.ORDER_NOT_FOUND));
        if (!order.getStatus().equals(OrderStatus.PENDING)) {
            throw new CustomRuntimeException(ErrorCode.ORDER_NOT_EDIT);
        }
        var orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new CustomRuntimeException(ErrorCode.ORDER_ITEM_NOT_FOUND));
        order.getOrderItems().remove(orderItem);
        orderRepository.save(order);

        return ApiResponse.<Void>builder()
                .message("Order item canceled")
                .build();
    }

    @Override
    @Transactional
    public ApiResponse<Void> CancelOrder(String orderId) {
        var order = orderRepository.findOrderActiveByOrderId(orderId)
                .orElseThrow(() -> new CustomRuntimeException(ErrorCode.ORDER_NOT_FOUND));
        if (!order.getStatus().equals(OrderStatus.PENDING)) {
            throw new CustomRuntimeException(ErrorCode.ORDER_NOT_EDIT);
        }
        order.setStatus(OrderStatus.CANCELED);
        orderRepository.save(order);
        return ApiResponse.<Void>builder()
                .message("Order canceled")
                .build();
    }

    @Override
    public ApiResponse<List<OrderResponse>> getOrder() {
        var user = userRepository.findByEmailAndNotDeleted(AuthUtils.getUserCurrent())
                .orElseThrow(() -> new CustomRuntimeException(ErrorCode.USER_NOT_FOUND));

        Specification<OrderEntity> sep = Specification.where(
                (root, query, cb) -> cb.equal(root.get("user_id"), user.getId())
        );
        sep.and((root, query, cb) -> cb.isNull(root.get("deletedAt")));
        var orders = orderRepository.findAll(sep);
        var resp = orders.stream().map(
                order -> {

                    var items = order.getOrderItems().stream().map(
                            item -> {
                                return OrderItemResponse.builder()
                                        .id(item.getId())
                                        .quantity(item.getQuantity())
                                        .variantName(item.getVariant().getProduct().getTitle())
                                        .totalPrice(item.getItem_total_price())
                                        .build();
                            }
                    ).collect(Collectors.toList());
                    var address = userDeliveryAddressRepository.findDeliveryAddressActive(order.getDeliveryAddress().getId())
                            .orElseThrow(() -> new CustomRuntimeException(ErrorCode.ADDRESS_NOT_FOUND));
                    var addressRe = "Ward :" + address.getWard() + "- District :" + address.getDistrict() + ", Province :" + address.getProvince();
                    var totalPrice = order.getOrderItems().stream()
                            .map(OrderItemEntity::getItem_total_price) // Stream<BigDecimal>
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return OrderResponse.builder()
                            .orderItems(items)
                            .address(addressRe)
                            .guidePosition(address.getGuide_position())
                            .createdAt(order.getCreatedAt())
                            .totalPrice(totalPrice)
                            .build();
                }
        ).toList();
        return ApiResponse.<List<OrderResponse>>builder()
                .result(resp)
                .build();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteOrder(DeleteOrderRequest request) {
        request.getIds().stream().peek(
                orderId -> {
                    var order = orderRepository.findOrderActiveByOrderId(orderId)
                            .orElseThrow(() -> new CustomRuntimeException(ErrorCode.ORDER_NOT_FOUND));
                    order.setDeletedAt(LocalDateTime.now());
                    orderRepository.save(order);
                }
        );
        return ApiResponse.<Void>builder()
                .message("Order deleted")
                .build();
    }
}
