package com.ecommerce.service;

import com.ecommerce.entity.Order;
import com.ecommerce.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final OrderRepository orderRepository;

    public List<Order> getAssignedOrders(Long staffId) {
        return orderRepository.findByAssignedStaffId(staffId);
    }
}