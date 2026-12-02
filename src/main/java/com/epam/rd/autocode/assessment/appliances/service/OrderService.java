package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Orders;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {
    List<Orders> findAll();
    Orders findById(Long id);
    Orders save(Orders order);
    void deleteById(Long id);
    void approveOrder(Long id);
    void unapproveOrder(Long id);
    void addApplianceToOrder(Long orderId, Long applianceId, Long number, BigDecimal price);
}