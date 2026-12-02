package com.epam.rd.autocode.assessment.appliances;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.model.User;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ModelTest {

    @Test
    void shouldTestUserClientAndEmployee() {
        User user = new User(1L, "Alice", "alice@example.com", "Pass1!");
        assertEquals(1L, user.getId());
        assertEquals("Alice", user.getName());
        assertEquals("alice@example.com", user.getEmail());
        assertEquals("Pass1!", user.getPassword());

        Client client = new Client(2L, "Bob", "bob@example.com", "Pass2!", "4111222233334444");
        assertEquals(2L, client.getId());
        assertEquals("Bob", client.getName());
        assertEquals("bob@example.com", client.getEmail());
        assertEquals("Pass2!", client.getPassword());
        assertEquals("4111222233334444", client.getCard());

        Client emptyClient = new Client();
        emptyClient.setCard("5555");
        assertEquals("5555", emptyClient.getCard());

        Employee employee = new Employee(3L, "Eve", "eve@example.com", "Pass3!", "Sales");
        assertEquals(3L, employee.getId());
        assertEquals("Eve", employee.getName());
        assertEquals("eve@example.com", employee.getEmail());
        assertEquals("Pass3!", employee.getPassword());
        assertEquals("Sales", employee.getDepartment());

        Employee emptyEmployee = new Employee();
        emptyEmployee.setDepartment("Support");
        assertEquals("Support", emptyEmployee.getDepartment());
    }

    @Test
    void shouldTestManufacturerApplianceAndOrderRow() {
        Manufacturer manufacturer = new Manufacturer(10L, "Bosch");
        assertEquals(10L, manufacturer.getId());
        assertEquals("Bosch", manufacturer.getName());

        Manufacturer emptyManufacturer = new Manufacturer();
        emptyManufacturer.setId(11L);
        emptyManufacturer.setName("LG");
        assertEquals(11L, emptyManufacturer.getId());
        assertEquals("LG", emptyManufacturer.getName());

        Appliance appliance = new Appliance(
                20L,
                "Fridge",
                Category.BIG,
                "KGN39",
                manufacturer,
                PowerType.AC220,
                "NoFrost",
                "Large fridge",
                250,
                BigDecimal.valueOf(1200)
        );
        assertEquals(20L, appliance.getId());
        assertEquals("Fridge", appliance.getName());
        assertEquals(Category.BIG, appliance.getCategory());
        assertEquals("KGN39", appliance.getModel());
        assertEquals(manufacturer, appliance.getManufacturer());
        assertEquals(PowerType.AC220, appliance.getPowerType());
        assertEquals("NoFrost", appliance.getCharacteristic());
        assertEquals("Large fridge", appliance.getDescription());
        assertEquals(250, appliance.getPower());
        assertEquals(BigDecimal.valueOf(1200), appliance.getPrice());

        Appliance emptyAppliance = new Appliance();
        emptyAppliance.setId(21L);
        emptyAppliance.setCategory(Category.SMALL);
        emptyAppliance.setPowerType(PowerType.ACCUMULATOR);
        assertEquals(21L, emptyAppliance.getId());
        assertEquals(Category.SMALL, emptyAppliance.getCategory());
        assertEquals(PowerType.ACCUMULATOR, emptyAppliance.getPowerType());

        OrderRow row = new OrderRow(30L, appliance, 2L, BigDecimal.valueOf(2400));
        assertEquals(30L, row.getId());
        assertEquals(appliance, row.getAppliance());
        assertEquals(2L, row.getNumber());
        assertEquals(BigDecimal.valueOf(2400), row.getAmount());

        OrderRow emptyRow = new OrderRow();
        emptyRow.setId(31L);
        emptyRow.setAppliance(appliance);
        emptyRow.setNumber(1L);
        emptyRow.setAmount(BigDecimal.valueOf(1200));
        assertEquals(31L, emptyRow.getId());
        assertEquals(BigDecimal.valueOf(1200), emptyRow.getAmount());
    }

    @Test
    void shouldTestOrdersAndCalculateAmount() {
        Orders emptyOrder = new Orders();
        assertNotNull(emptyOrder.getOrderRowSet());
        assertTrue(emptyOrder.getOrderRowSet().isEmpty());
        assertEquals(BigDecimal.ZERO, emptyOrder.getAmount());

        emptyOrder.setOrderRowSet(null);
        assertEquals(BigDecimal.ZERO, emptyOrder.getAmount());

        OrderRow row1 = new OrderRow(1L, null, 1L, BigDecimal.valueOf(300));
        OrderRow row2 = new OrderRow(2L, null, 2L, BigDecimal.valueOf(700));
        OrderRow rowWithNullAmount = new OrderRow(3L, null, 1L, null);

        Set<OrderRow> rows = new HashSet<>();
        rows.add(row1);
        rows.add(row2);
        rows.add(rowWithNullAmount);

        Client client = new Client();
        Employee employee = new Employee();

        Orders order = new Orders(5L, client, employee, rows, true);
        assertEquals(5L, order.getId());
        assertEquals(client, order.getClient());
        assertEquals(employee, order.getEmployee());
        assertTrue(order.getApproved());
        assertEquals(BigDecimal.valueOf(1000), order.getAmount());
    }
}