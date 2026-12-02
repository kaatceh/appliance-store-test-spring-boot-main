package com.epam.rd.autocode.assessment.appliances;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.OrderServiceImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private ApplianceRepository applianceRepository;

    @Mock
    private ApplianceInOrderRepository applianceInOrderRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void shouldFindAllOrders() {
        when(ordersRepository.findAll()).thenReturn(List.of(new Orders()));

        assertEquals(1, orderService.findAll().size());
        verify(ordersRepository).findAll();
    }

    @Test
    void shouldFindOrderByIdOrThrow() {
        Orders order = new Orders();
        order.setId(10L);
        when(ordersRepository.findById(10L)).thenReturn(Optional.of(order));
        when(ordersRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(10L, orderService.findById(10L).getId());
        assertThrows(IllegalArgumentException.class, () -> orderService.findById(99L));
    }

    @Test
    void shouldSaveOrderNormallyAndDefaultApprovedToFalse() {
        Orders order = new Orders();
        when(ordersRepository.save(order)).thenReturn(order);

        Orders saved = orderService.save(order);

        assertEquals(order, saved);
        assertFalse(order.getApproved());
        verify(ordersRepository).save(order);
    }

    @Test
    void shouldSaveOrderNormallyWhenIdExistsInRepository() {
        Orders order = new Orders();
        order.setId(50L);
        order.setApproved(false);

        when(ordersRepository.existsById(50L)).thenReturn(true);
        when(ordersRepository.save(order)).thenReturn(order);

        Orders saved = orderService.save(order);

        assertEquals(50L, saved.getId());
        verify(ordersRepository).save(order);
    }

    @Test
    void shouldInsertOrderWithExplicitIdWhenNotExists() {
        ReflectionTestUtils.setField(orderService, "entityManager", entityManager);

        Client client = new Client();
        client.setId(2L);
        Employee employee = new Employee();
        employee.setId(3L);

        Orders order = new Orders();
        order.setId(77L);
        order.setApproved(true);
        order.setClient(client);
        order.setEmployee(employee);

        Orders persisted = new Orders();
        persisted.setId(77L);
        persisted.setApproved(true);

        when(ordersRepository.existsById(77L)).thenReturn(false);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.setParameter(anyInt(), any())).thenReturn(query);
        when(query.executeUpdate()).thenReturn(1);
        when(ordersRepository.findById(77L)).thenReturn(Optional.of(persisted));

        Orders result = orderService.save(order);

        assertEquals(77L, result.getId());
        assertTrue(result.getApproved());
        verify(entityManager).flush();
    }

    @Test
    void shouldInsertOrderWithNullClientAndEmployeeWhenNotExists() {
        ReflectionTestUtils.setField(orderService, "entityManager", entityManager);

        Orders order = new Orders();
        order.setId(88L);

        Orders persisted = new Orders();
        persisted.setId(88L);

        when(ordersRepository.existsById(88L)).thenReturn(false);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.setParameter(anyInt(), any())).thenReturn(query);
        when(query.executeUpdate()).thenReturn(1);
        when(ordersRepository.findById(88L)).thenReturn(Optional.of(persisted));

        Orders result = orderService.save(order);

        assertEquals(88L, result.getId());
        assertFalse(order.getApproved());
    }

    @Test
    void shouldDeleteApproveAndUnapproveOrder() {
        Orders order = new Orders();
        order.setId(1L);
        order.setApproved(false);

        when(ordersRepository.findById(1L)).thenReturn(Optional.of(order));
        when(ordersRepository.save(order)).thenReturn(order);

        orderService.approveOrder(1L);
        assertTrue(order.getApproved());

        orderService.unapproveOrder(1L);
        assertFalse(order.getApproved());

        orderService.deleteById(1L);
        verify(ordersRepository).deleteById(1L);
    }

    @Test
    void shouldAddApplianceToOrderWithCustomAndDefaultQtyAndPrice() {
        Orders order = new Orders();
        order.setId(10L);
        order.setOrderRowSet(new HashSet<>());

        Appliance appliance = new Appliance();
        appliance.setId(20L);
        appliance.setPrice(BigDecimal.valueOf(500));

        when(ordersRepository.findById(10L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(20L)).thenReturn(Optional.of(appliance));
        when(ordersRepository.save(order)).thenReturn(order);

        orderService.addApplianceToOrder(10L, 20L, 2L, BigDecimal.valueOf(600));
        orderService.addApplianceToOrder(10L, 20L, null, null);

        assertEquals(2, order.getOrderRowSet().size());
    }

    @Test
    void shouldDefaultQuantityToOneWhenNumberIsZeroOrNegative() {
        Orders order = new Orders();
        order.setId(10L);
        order.setOrderRowSet(new HashSet<>());

        Appliance appliance = new Appliance();
        appliance.setId(20L);
        appliance.setPrice(BigDecimal.valueOf(250));

        when(ordersRepository.findById(10L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(20L)).thenReturn(Optional.of(appliance));
        when(ordersRepository.save(order)).thenReturn(order);

        orderService.addApplianceToOrder(10L, 20L, 0L, BigDecimal.valueOf(250));

        assertEquals(1, order.getOrderRowSet().size());
        OrderRow added = order.getOrderRowSet().iterator().next();
        assertEquals(1L, added.getNumber());
        assertEquals(BigDecimal.valueOf(250), added.getAmount());
    }

    @Test
    void shouldThrowWhenAddingNonExistentApplianceToOrder() {
        Orders order = new Orders();
        order.setId(10L);

        when(ordersRepository.findById(10L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> orderService.addApplianceToOrder(10L, 404L, 1L, BigDecimal.TEN));
    }
}