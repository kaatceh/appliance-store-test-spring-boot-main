package com.epam.rd.autocode.assessment.appliances;

import com.epam.rd.autocode.assessment.appliances.controller.ApplianceController;
import com.epam.rd.autocode.assessment.appliances.controller.OrdersController;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderCreateDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.support.BindingAwareModelMap;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class ApplianceAndOrdersControllerTest {

    @Mock
    private ApplianceService applianceService;

    @Mock
    private ManufacturerService manufacturerService;

    @Mock
    private OrderService orderService;

    @Mock
    private ClientService clientService;

    @Mock
    private EmployeeService employeeService;

    private MockMvc applianceMockMvc;
    private MockMvc ordersMockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        ApplianceController applianceController = new ApplianceController(applianceService, manufacturerService);
        applianceMockMvc = MockMvcBuilders.standaloneSetup(applianceController)
                .setValidator(validator)
                .build();

        OrdersController ordersController = new OrdersController(
                orderService, clientService, employeeService, applianceService);
        ordersMockMvc = MockMvcBuilders.standaloneSetup(ordersController)
                .setValidator(validator)
                .build();
    }

    // --- ApplianceController tests ---

    @Test
    void shouldListAppliances() throws Exception {
        Appliance appliance = new Appliance();
        appliance.setId(1L);
        Page<Appliance> page = new PageImpl<>(List.of(appliance));
        when(applianceService.findPaginated(isNull(), eq("id"), eq("asc"), eq(0), eq(5)))
                .thenReturn(page);

        applianceMockMvc.perform(get("/appliances"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/appliances"))
                .andExpect(model().attributeExists("appliancePage", "appliances", "currentPage",
                        "totalPages", "totalItems", "size", "sortField", "sortDir"));
    }

    @Test
    void shouldShowAddApplianceForm() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of());

        applianceMockMvc.perform(get("/appliances/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("appliance", "categories", "manufacturers", "powerTypes"));
    }

    @Test
    void shouldAddApplianceWhenValid() throws Exception {
        Manufacturer manufacturer = new Manufacturer();
        manufacturer.setId(10L);
        when(manufacturerService.findById(10L)).thenReturn(manufacturer);

        Category category = Category.values()[0];
        PowerType powerType = PowerType.values()[0];

        applianceMockMvc.perform(post("/appliances/add-appliance")
                        .param("name", "Fridge")
                        .param("category", category.name())
                        .param("model", "X200")
                        .param("manufacturerId", "10")
                        .param("powerType", powerType.name())
                        .param("characteristic", "NoFrost")
                        .param("description", "Spacious fridge")
                        .param("power", "150")
                        .param("price", "599.99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"));

        verify(applianceService).save(any(Appliance.class));
    }

    @Test
    void shouldReturnFormWhenAddApplianceInvalid() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of());

        applianceMockMvc.perform(post("/appliances/add-appliance")
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("categories", "manufacturers", "powerTypes"));
    }

    @Test
    void shouldShowEditApplianceFormWithManufacturer() throws Exception {
        Manufacturer manufacturer = new Manufacturer();
        manufacturer.setId(5L);

        Appliance existing = new Appliance();
        existing.setId(2L);
        existing.setName("Microwave");
        existing.setCategory(Category.values()[0]);
        existing.setModel("M-10");
        existing.setManufacturer(manufacturer);
        existing.setPowerType(PowerType.values()[0]);
        existing.setCharacteristic("Grill");
        existing.setDescription("Compact");
        existing.setPower(800);
        existing.setPrice(BigDecimal.valueOf(120));

        when(applianceService.findById(2L)).thenReturn(existing);
        when(manufacturerService.findAll()).thenReturn(List.of(manufacturer));

        applianceMockMvc.perform(get("/appliances/2/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("appliance", "categories", "manufacturers", "powerTypes"));
    }

    @Test
    void shouldShowEditApplianceFormWithoutManufacturer() throws Exception {
        Appliance existing = new Appliance();
        existing.setId(3L);
        existing.setManufacturer(null);

        when(applianceService.findById(3L)).thenReturn(existing);
        when(manufacturerService.findAll()).thenReturn(List.of());

        applianceMockMvc.perform(get("/appliances/3/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"));
    }

    @Test
    void shouldUpdateApplianceWhenValid() throws Exception {
        Manufacturer manufacturer = new Manufacturer();
        manufacturer.setId(10L);
        when(manufacturerService.findById(10L)).thenReturn(manufacturer);

        Category category = Category.values()[0];
        PowerType powerType = PowerType.values()[0];

        applianceMockMvc.perform(post("/appliances/2/edit")
                        .param("name", "Updated Fridge")
                        .param("category", category.name())
                        .param("model", "X201")
                        .param("manufacturerId", "10")
                        .param("powerType", powerType.name())
                        .param("characteristic", "Inverter")
                        .param("description", "Updated description")
                        .param("power", "180")
                        .param("price", "650.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"));

        verify(applianceService).save(any(Appliance.class));
    }

    @Test
    void shouldReturnFormWhenUpdateApplianceInvalid() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of());

        applianceMockMvc.perform(post("/appliances/2/edit")
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"));
    }

    @Test
    void shouldDeleteAppliance() throws Exception {
        applianceMockMvc.perform(get("/appliances/4/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"));

        verify(applianceService).deleteById(4L);
    }

    // --- OrdersController tests ---

    @Test
    void shouldListOrders() throws Exception {
        when(orderService.findAll()).thenReturn(List.of(new Orders()));

        ordersMockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/orders"))
                .andExpect(model().attributeExists("orders"));
    }

    @Test
    void shouldShowAddOrderForm() throws Exception {
        when(clientService.findAll()).thenReturn(List.of());
        when(employeeService.findAll()).thenReturn(List.of());

        ordersMockMvc.perform(get("/orders/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/newOrder"))
                .andExpect(model().attributeExists("order", "clients", "employees"));
    }

    @Test
    void shouldAddOrderWhenValid() throws Exception {
        Client client = new Client();
        client.setId(1L);
        Employee employee = new Employee();
        employee.setId(2L);

        when(clientService.findById(1L)).thenReturn(client);
        when(employeeService.findById(2L)).thenReturn(employee);

        ordersMockMvc.perform(post("/orders/add-order")
                        .param("clientId", "1")
                        .param("employeeId", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        verify(orderService).save(any(Orders.class));
    }

    @Test
    void shouldReturnFormWhenAddOrderInvalid() throws Exception {
        when(clientService.findAll()).thenReturn(List.of());
        when(employeeService.findAll()).thenReturn(List.of());

        ordersMockMvc.perform(post("/orders/add-order"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/newOrder"))
                .andExpect(model().attributeExists("clients", "employees"));
    }

    @Test
    void shouldDeleteApproveUnapproveOrder() throws Exception {
        ordersMockMvc.perform(get("/orders/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));
        verify(orderService).deleteById(1L);

        ordersMockMvc.perform(get("/orders/1/approved"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));
        verify(orderService).approveOrder(1L);

        ordersMockMvc.perform(get("/orders/1/unapproved"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));
        verify(orderService).unapproveOrder(1L);
    }

    @Test
    void shouldEditOrder() throws Exception {
        Orders order = new Orders();
        order.setId(5L);
        order.setOrderRowSet(Set.of());
        when(orderService.findById(5L)).thenReturn(order);

        ordersMockMvc.perform(get("/orders/5/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/editOrder"))
                .andExpect(model().attributeExists("order", "rows"));
    }

    @Test
    void shouldChoiceApplianceForOrder() throws Exception {
        when(applianceService.findAll()).thenReturn(List.of());

        ordersMockMvc.perform(get("/orders/7/choice-appliance"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/choiceAppliance"))
                .andExpect(model().attributeExists("ordersId", "appliances"));
    }

    @Test
    void shouldAddApplianceIntoOrderWithPathAndParamId() throws Exception {
        ordersMockMvc.perform(post("/orders/7/add-into-order")
                        .param("applianceId", "3")
                        .param("numbers", "2")
                        .param("price", "250.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/7/edit"));

        verify(orderService).addApplianceToOrder(eq(7L), eq(3L), eq(2L), eq(new BigDecimal("250.00")));

        ordersMockMvc.perform(post("/orders/add-into-order")
                        .param("ordersId", "8")
                        .param("applianceId", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/8/edit"));

        verify(orderService).addApplianceToOrder(eq(8L), eq(4L), isNull(), isNull());
    }

    @Test
    void shouldHandleNullAssociationsInToEntityDirectly() {
        ApplianceController applianceController = new ApplianceController(applianceService, manufacturerService);
        ApplianceDto applianceDto = ApplianceDto.builder()
                .name("NoMfg")
                .category(Category.values()[0])
                .model("M1")
                .manufacturerId(null)
                .powerType(PowerType.values()[0])
                .characteristic("Char")
                .description("Desc")
                .power(100)
                .price(BigDecimal.valueOf(50))
                .build();
        BeanPropertyBindingResult applianceErrors = new BeanPropertyBindingResult(applianceDto, "appliance");
        applianceController.addAppliance(applianceDto, applianceErrors, new BindingAwareModelMap());
        verify(applianceService).save(any(Appliance.class));

        OrdersController ordersController = new OrdersController(
                orderService, clientService, employeeService, applianceService);
        OrderCreateDto orderDto = new OrderCreateDto();
        BeanPropertyBindingResult orderErrors = new BeanPropertyBindingResult(orderDto, "order");
        ordersController.addOrder(orderDto, orderErrors, new BindingAwareModelMap());
        verify(orderService).save(any(Orders.class));
    }
}