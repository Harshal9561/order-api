package com.harshal_it.serviceImpl;

import com.harshal_it.dto.*;
import com.harshal_it.entity.CustomerEntity;
import com.harshal_it.entity.OrderEntity;
import com.harshal_it.entity.OrderItem;
import com.harshal_it.entity.ShippingEntity;
import com.harshal_it.mapper.AddressMapper;
import com.harshal_it.mapper.CustomerMapper;
import com.harshal_it.mapper.OrderItemMapper;
import com.harshal_it.mapper.OrderMapper;
import com.harshal_it.repo.CustomerRepo;
import com.harshal_it.repo.OrderItemRepo;
import com.harshal_it.repo.OrderRepo;
import com.harshal_it.repo.ShippingAddressRepo;
import com.harshal_it.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;


@Service
    public class OrderServiceImpl implements OrderService {

        @Autowired
        private OrderRepo orderRepo;

        @Autowired
        private OrderItemRepo itemRepo;

        @Autowired
        private CustomerRepo customerRepo;

        @Autowired
        private ShippingAddressRepo addressRepo;

        @Autowired
        private RazorpayService razorpayService;

        @Override
        public PurchaseOrderResponseDto createOrder(PurchaseOrderRequestDto orderRequestDto) throws Exception {

            CustomerDto customerDto = orderRequestDto.getCustomerDto();
            AddressDto addressDto = orderRequestDto.getAddressDto();
            OrderDto orderDto = orderRequestDto.getOrderDto();
            List<OrderItemDto> orderItemDtoList = orderRequestDto.getOrderItemDtoList();

            // Saving Customer
            CustomerEntity customerEntity = customerRepo.findByEmail(customerDto.getEmail());
            if (customerEntity == null) {
                customerEntity = CustomerMapper.convertToEntity(customerDto);
                customerRepo.save(customerEntity);
                // TODO : Interservice communication
            }

            // Saving Address
            ShippingEntity addressEntity = null;

            if (addressDto.getAddrId() == null) {
                addressEntity = AddressMapper.toEntity(addressDto);
                addressEntity.setCustomer(customerEntity); // association mapping
                addressRepo.save(addressEntity);
            } else {
                addressEntity = addressRepo.findById(addressDto.getAddrId()).get();
            }

            // Saving ORDER
            String orderTrackingNum = generateRandomTrackingNumber();
            orderDto.setOrderTrackingNum(orderTrackingNum);

            String razorpayOrderId = razorpayService.createRazorpayOrder(orderDto.getTotalPrice());
            orderDto.setRazorpayOrderId(razorpayOrderId);
            orderDto.setOrderStatus("CREATED");
            orderDto.setPaymentStatus("PENDING");

            OrderEntity orderEntity = OrderMapper.convertToEntity(orderDto);
            orderEntity.setCustomer(customerEntity); // ASSOCIATION MAPPING
            orderEntity.setShippingEntity(addressEntity); // ASSOCIATION MAPPING

            orderEntity.setCustomerEmail(customerEntity.getEmail());

            orderEntity = orderRepo.save(orderEntity);

            // SAVE ORDER ITEMS
            for (OrderItemDto itemDto : orderItemDtoList) {
                OrderItem orderItemEntity = OrderItemMapper.convertToEntity(itemDto);
                orderItemEntity.setOrder(orderEntity); // Association Mapping
                itemRepo.save(orderItemEntity);
            }

            // prepare final response
            PurchaseOrderResponseDto responseDto = new PurchaseOrderResponseDto();
            responseDto.setRazorpayOrderId(razorpayOrderId);
            responseDto.setOrderTrackingNumber(orderTrackingNum);
            responseDto.setOrderStatus("CREATED");
            responseDto.setPaymentStatus("PENDING");

            return responseDto;
        }

        @Override
        public PurchaseOrderResponseDto updateOrder(UpdateOrderRequestDto updateOrderRequestDto) {

            OrderEntity orderEntity = orderRepo.findByOrderTrackingNo(updateOrderRequestDto.getOrderTrackingNum());

            orderEntity.setRazorpayPaymentId(updateOrderRequestDto.getRazorpayPaymentId());
            orderEntity.setPaymentStatus("COMPLETED");
            orderEntity.setOrderStatus("CONFIRMED");
            orderRepo.save(orderEntity);

            // prepare final response
            PurchaseOrderResponseDto responseDto = new PurchaseOrderResponseDto();
            responseDto.setRazorpayOrderId(orderEntity.getRazorpayOrderId());
           responseDto.setOrderTrackingNumber(orderEntity.getOrderTrackingNo());
            responseDto.setOrderStatus(orderEntity.getOrderStatus());
            responseDto.setPaymentStatus("COMPLETED");

            return responseDto;
        }

        @Override
        public PurchaseOrderResponseDto cancelOrder(String orderTrackingNumber) throws Exception {

            OrderEntity orderEntity = orderRepo.findByOrderTrackingNo(orderTrackingNumber);
            orderEntity.setOrderStatus("CANCELLED");
            orderEntity.setPaymentStatus("REFUND-IN-PROGRESS");
           // orderEntity.setDeliveyDate(null);
            orderRepo.save(orderEntity);

            int totalPrice = orderEntity.getPrice().intValue();

            razorpayService.refundPayment(orderEntity.getRazorpayPaymentId(), totalPrice * 100);

            // prepare final response
            PurchaseOrderResponseDto responseDto = new PurchaseOrderResponseDto();
            responseDto.setRazorpayOrderId(orderEntity.getRazorpayOrderId());
           responseDto.setOrderTrackingNumber(orderEntity.getOrderTrackingNo());
            responseDto.setOrderStatus(orderEntity.getOrderStatus());
            responseDto.setPaymentStatus("REFUND-IN-PROGRESS");
            return responseDto;
        }

        @Override
        public List<OrderDto> getCustomerOrders(String customerEmail) {
            List<OrderEntity> ordersList = orderRepo.findByCustomerEmail(customerEmail);
            return ordersList.stream().map(OrderMapper::convertToDto).toList();
        }


        private String generateRandomTrackingNumber() {

            // get the current timestamp
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String timestamp = sdf.format(new Date());

            // generate random uuid
            String uuid = UUID.randomUUID().toString().substring(0, 5).toUpperCase();

            // combine OD with timestamp and UUID
            return "OD" + timestamp + uuid;
        }
    }

