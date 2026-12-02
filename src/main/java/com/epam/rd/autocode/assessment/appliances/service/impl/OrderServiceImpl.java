package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrdersRepository ordersRepository;
    private final ApplianceRepository applianceRepository;
    private final ApplianceInOrderRepository applianceInOrderRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Loggable
    public List<Orders> findAll() {
        return ordersRepository.findAll().stream()
                .sorted(Comparator.comparing(Orders::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    @Loggable
    public Orders findById(Long id) {
        return ordersRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + id));
    }

    @Override
    @Transactional
    @Loggable
    public Orders save(Orders order) {
        if (order.getApproved() == null) {
            order.setApproved(false);
        }
        if (order.getId() != null && !ordersRepository.existsById(order.getId())) {
            Long clientId = order.getClient() != null ? order.getClient().getId() : null;
            Long employeeId = order.getEmployee() != null ? order.getEmployee().getId() : null;
            entityManager.createNativeQuery(
                            "INSERT INTO orders (id, approved, client_id, employee_id) VALUES (?, ?, ?, ?)")
                    .setParameter(1, order.getId())
                    .setParameter(2, order.getApproved())
                    .setParameter(3, clientId)
                    .setParameter(4, employeeId)
                    .executeUpdate();
            entityManager.flush();
            return findById(order.getId());
        }
        return ordersRepository.save(order);
    }

    @Override
    @Transactional
    @Loggable
    public void deleteById(Long id) {
        ordersRepository.deleteById(id);
    }

    @Override
    @Transactional
    @Loggable
    public void approveOrder(Long id) {
        Orders order = findById(id);
        order.setApproved(true);
        ordersRepository.save(order);
    }

    @Override
    @Transactional
    @Loggable
    public void unapproveOrder(Long id) {
        Orders order = findById(id);
        order.setApproved(false);
        ordersRepository.save(order);
    }

    @Override
    @Transactional
    @Loggable
    public void addApplianceToOrder(Long orderId, Long applianceId, Long number, BigDecimal price) {
        Orders order = findById(orderId);
        Appliance appliance = applianceRepository.findById(applianceId)
                .orElseThrow(() -> new IllegalArgumentException("Appliance not found with id: " + applianceId));

        long qty = (number != null && number > 0) ? number : 1L;
        BigDecimal unitPrice = (price != null) ? price : appliance.getPrice();
        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(qty));

        OrderRow row = new OrderRow();
        row.setAppliance(appliance);
        row.setNumber(qty);
        row.setAmount(totalAmount);

        order.getOrderRowSet().add(row);
        ordersRepository.save(order);
    }
}