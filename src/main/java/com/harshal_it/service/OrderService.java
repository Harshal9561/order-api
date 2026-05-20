package com.harshal_it.service;

import com.harshal_it.dto.OrderDto;
import com.harshal_it.dto.PurchaseOrderRequestDto;
import com.harshal_it.dto.PurchaseOrderResponseDto;
import com.harshal_it.dto.UpdateOrderRequestDto;

import java.util.List;

public interface OrderService {

    public PurchaseOrderResponseDto createOrder(PurchaseOrderRequestDto orderRequestDto) throws Exception;

    public PurchaseOrderResponseDto updateOrder(UpdateOrderRequestDto updateOrderRequestDto)  throws  Exception;

    public PurchaseOrderResponseDto cancelOrder(String orderTrackingNumber)  throws  Exception;

    public List<OrderDto> getCustomerOrders(String customerEmail);
}
