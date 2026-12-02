package com.epam.rd.autocode.assessment.appliances;

import com.epam.rd.autocode.assessment.appliances.config.MainConfig;
import com.epam.rd.autocode.assessment.appliances.config.SecurityConfig;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderCreateDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ConfigModelAndDtoCoverageTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCoverMainConfigBeansAndInterceptor() {
        MainConfig mainConfig = new MainConfig();
        assertNotNull(mainConfig.localeResolver());
        assertNotNull(mainConfig.localeChangeInterceptor());

        InterceptorRegistry registry = new InterceptorRegistry();
        mainConfig.addInterceptors(registry);
    }

    @Test
    void shouldCoverSecurityConfigBeansAndFilterChain() throws Exception {
        SecurityConfig securityConfig = new SecurityConfig();
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        assertNotNull(encoder);

        UserDetailsService userDetailsService = securityConfig.userDetailsService(encoder);
        assertNotNull(userDetailsService.loadUserByUsername("employee@gmail.com"));
        assertNotNull(userDetailsService.loadUserByUsername("client@gmail.com"));

        mockMvc.perform(get("/appliances"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCoverAllDtosAndLombokMethods() {
        ApplianceDto.ApplianceDtoBuilder appBuilder = ApplianceDto.builder()
                .id(1L)
                .name("Fridge")
                .category(Category.BIG)
                .model("M1")
                .manufacturerId(2L)
                .powerType(PowerType.AC220)
                .characteristic("Char")
                .description("Desc")
                .power(200)
                .price(BigDecimal.TEN);
        assertNotNull(appBuilder.toString());
        ApplianceDto app1 = appBuilder.build();

        ApplianceDto app2 = new ApplianceDto(
                1L, "Fridge", Category.BIG, "M1", 2L, PowerType.AC220, "Char", "Desc", 200, BigDecimal.TEN);
        ApplianceDto appEmpty = new ApplianceDto();
        appEmpty.setId(app1.getId());
        appEmpty.setName(app1.getName());
        appEmpty.setCategory(app1.getCategory());
        appEmpty.setModel(app1.getModel());
        appEmpty.setManufacturerId(app1.getManufacturerId());
        appEmpty.setPowerType(app1.getPowerType());
        appEmpty.setCharacteristic(app1.getCharacteristic());
        appEmpty.setDescription(app1.getDescription());
        appEmpty.setPower(app1.getPower());
        appEmpty.setPrice(app1.getPrice());

        assertEquals(app2, app1);
        assertEquals(appEmpty, app1);
        assertEquals(app2.hashCode(), app1.hashCode());
        assertEquals(appEmpty.hashCode(), app1.hashCode());
        assertNotNull(app1.toString());
        assertNotNull(appEmpty.toString());
        assertNotEquals(null, app1);
        assertNotEquals("not-a-dto", app1);
        assertNotEquals(new ApplianceDto(), app1);
        assertNotEquals(new ApplianceDto(), appEmpty);

        ClientDto.ClientDtoBuilder clientBuilder = ClientDto.builder()
                .id(1L).name("Ivan").email("ivan@test.com").password("Pass1!").card("1234");
        assertNotNull(clientBuilder.toString());
        ClientDto client1 = clientBuilder.build();
        ClientDto client2 = new ClientDto(1L, "Ivan", "ivan@test.com", "Pass1!", "1234");
        ClientDto clientEmpty = new ClientDto();
        clientEmpty.setId(client1.getId());
        clientEmpty.setName(client1.getName());
        clientEmpty.setEmail(client1.getEmail());
        clientEmpty.setPassword(client1.getPassword());
        clientEmpty.setCard(client1.getCard());

        assertEquals(client2, client1);
        assertEquals(clientEmpty, client1);
        assertEquals(client2.hashCode(), client1.hashCode());
        assertEquals(clientEmpty.hashCode(), client1.hashCode());
        assertNotNull(client1.toString());
        assertNotNull(clientEmpty.toString());
        assertNotEquals(null, client1);
        assertNotEquals("not-a-dto", client1);
        assertNotEquals(new ClientDto(), client1);
        assertNotEquals(new ClientDto(), clientEmpty);

        EmployeeDto.EmployeeDtoBuilder empBuilder = EmployeeDto.builder()
                .id(2L).name("Anna").email("anna@test.com").password("Pass1!").department("Sales");
        assertNotNull(empBuilder.toString());
        EmployeeDto emp1 = empBuilder.build();
        EmployeeDto emp2 = new EmployeeDto(2L, "Anna", "anna@test.com", "Pass1!", "Sales");
        EmployeeDto empEmpty = new EmployeeDto();
        empEmpty.setId(emp1.getId());
        empEmpty.setName(emp1.getName());
        empEmpty.setEmail(emp1.getEmail());
        empEmpty.setPassword(emp1.getPassword());
        empEmpty.setDepartment(emp1.getDepartment());

        assertEquals(emp2, emp1);
        assertEquals(empEmpty, emp1);
        assertEquals(emp2.hashCode(), emp1.hashCode());
        assertEquals(empEmpty.hashCode(), emp1.hashCode());
        assertNotNull(emp1.toString());
        assertNotNull(empEmpty.toString());
        assertNotEquals(null, emp1);
        assertNotEquals("not-a-dto", emp1);
        assertNotEquals(new EmployeeDto(), emp1);
        assertNotEquals(new EmployeeDto(), empEmpty);

        ManufacturerDto.ManufacturerDtoBuilder mfgBuilder = ManufacturerDto.builder().id(3L).name("LG");
        assertNotNull(mfgBuilder.toString());
        ManufacturerDto mfg1 = mfgBuilder.build();
        ManufacturerDto mfg2 = new ManufacturerDto(3L, "LG");
        ManufacturerDto mfgEmpty = new ManufacturerDto();
        mfgEmpty.setId(mfg1.getId());
        mfgEmpty.setName(mfg1.getName());

        assertEquals(mfg2, mfg1);
        assertEquals(mfgEmpty, mfg1);
        assertEquals(mfg2.hashCode(), mfg1.hashCode());
        assertEquals(mfgEmpty.hashCode(), mfg1.hashCode());
        assertNotNull(mfg1.toString());
        assertNotNull(mfgEmpty.toString());
        assertNotEquals(null, mfg1);
        assertNotEquals("not-a-dto", mfg1);
        assertNotEquals(new ManufacturerDto(), mfg1);
        assertNotEquals(new ManufacturerDto(), mfgEmpty);

        OrderCreateDto.OrderCreateDtoBuilder orderBuilder = OrderCreateDto.builder().id(4L).clientId(1L).employeeId(2L);
        assertNotNull(orderBuilder.toString());
        OrderCreateDto orderDto1 = orderBuilder.build();
        OrderCreateDto orderDto2 = new OrderCreateDto(4L, 1L, 2L);
        OrderCreateDto orderDtoEmpty = new OrderCreateDto();
        orderDtoEmpty.setId(orderDto1.getId());
        orderDtoEmpty.setClientId(orderDto1.getClientId());
        orderDtoEmpty.setEmployeeId(orderDto1.getEmployeeId());

        assertEquals(orderDto2, orderDto1);
        assertEquals(orderDtoEmpty, orderDto1);
        assertEquals(orderDto2.hashCode(), orderDto1.hashCode());
        assertEquals(orderDtoEmpty.hashCode(), orderDto1.hashCode());
        assertNotNull(orderDto1.toString());
        assertNotNull(orderDtoEmpty.toString());
        assertNotEquals(null, orderDto1);
        assertNotEquals("not-a-dto", orderDto1);
        assertNotEquals(new OrderCreateDto(), orderDto1);
        assertNotEquals(new OrderCreateDto(), orderDtoEmpty);
    }

    @Test
    void shouldCoverAllModelAccessorsConstructorsAndOrderAmount() {
        User userAll = new User(9L, "User Name", "user@test.com", "secret");
        assertEquals(9L, userAll.getId());
        assertEquals("User Name", userAll.getName());
        assertEquals("user@test.com", userAll.getEmail());
        assertEquals("secret", userAll.getPassword());

        User userEmpty = new User();
        userEmpty.setId(userAll.getId());
        userEmpty.setName(userAll.getName());
        userEmpty.setEmail(userAll.getEmail());
        userEmpty.setPassword(userAll.getPassword());
        assertEquals(9L, userEmpty.getId());
        assertEquals("User Name", userEmpty.getName());
        assertEquals("user@test.com", userEmpty.getEmail());
        assertEquals("secret", userEmpty.getPassword());

        Manufacturer mfgAll = new Manufacturer(1L, "Samsung");
        assertEquals(1L, mfgAll.getId());
        assertEquals("Samsung", mfgAll.getName());

        Manufacturer mfgEmpty = new Manufacturer();
        mfgEmpty.setId(mfgAll.getId());
        mfgEmpty.setName(mfgAll.getName());
        assertEquals(1L, mfgEmpty.getId());
        assertEquals("Samsung", mfgEmpty.getName());

        Appliance appAll = new Appliance(
                1L, "TV", Category.BIG, "QLED", mfgAll, PowerType.AC220, "4K", "Smart TV", 120, BigDecimal.valueOf(500));
        assertEquals(1L, appAll.getId());
        assertEquals("TV", appAll.getName());
        assertEquals(Category.BIG, appAll.getCategory());
        assertEquals("QLED", appAll.getModel());
        assertEquals(mfgAll, appAll.getManufacturer());
        assertEquals(PowerType.AC220, appAll.getPowerType());
        assertEquals("4K", appAll.getCharacteristic());
        assertEquals("Smart TV", appAll.getDescription());
        assertEquals(120, appAll.getPower());
        assertEquals(BigDecimal.valueOf(500), appAll.getPrice());

        Appliance appEmpty = new Appliance();
        appEmpty.setId(appAll.getId());
        appEmpty.setName(appAll.getName());
        appEmpty.setCategory(appAll.getCategory());
        appEmpty.setModel(appAll.getModel());
        appEmpty.setManufacturer(appAll.getManufacturer());
        appEmpty.setPowerType(appAll.getPowerType());
        appEmpty.setCharacteristic(appAll.getCharacteristic());
        appEmpty.setDescription(appAll.getDescription());
        appEmpty.setPower(appAll.getPower());
        appEmpty.setPrice(appAll.getPrice());
        assertEquals(1L, appEmpty.getId());
        assertEquals("TV", appEmpty.getName());
        assertEquals(Category.BIG, appEmpty.getCategory());
        assertEquals("QLED", appEmpty.getModel());
        assertEquals(mfgAll, appEmpty.getManufacturer());
        assertEquals(PowerType.AC220, appEmpty.getPowerType());
        assertEquals("4K", appEmpty.getCharacteristic());
        assertEquals("Smart TV", appEmpty.getDescription());
        assertEquals(120, appEmpty.getPower());
        assertEquals(BigDecimal.valueOf(500), appEmpty.getPrice());

        Client clientAll = new Client(1L, "Client", "c@test.com", "pw", "4111");
        assertEquals("4111", clientAll.getCard());
        Client clientEmpty = new Client();
        clientEmpty.setCard(clientAll.getCard());
        assertEquals("4111", clientEmpty.getCard());

        Employee empAll = new Employee(2L, "Emp", "e@test.com", "pw", "IT");
        assertEquals("IT", empAll.getDepartment());
        Employee empEmpty = new Employee();
        empEmpty.setDepartment(empAll.getDepartment());
        assertEquals("IT", empEmpty.getDepartment());

        OrderRow rowWithAmount = new OrderRow(1L, appAll, 2L, BigDecimal.valueOf(100));
        assertEquals(1L, rowWithAmount.getId());
        assertEquals(appAll, rowWithAmount.getAppliance());
        assertEquals(2L, rowWithAmount.getNumber());
        assertEquals(BigDecimal.valueOf(100), rowWithAmount.getAmount());

        OrderRow rowNullAmount = new OrderRow();
        rowNullAmount.setId(2L);
        rowNullAmount.setAppliance(appAll);
        rowNullAmount.setNumber(1L);
        rowNullAmount.setAmount(null);
        assertEquals(2L, rowNullAmount.getId());
        assertEquals(appAll, rowNullAmount.getAppliance());
        assertEquals(1L, rowNullAmount.getNumber());
        assertEquals(null, rowNullAmount.getAmount());

        Orders orderEmpty = new Orders();
        assertEquals(BigDecimal.ZERO, orderEmpty.getAmount());

        Set<OrderRow> rows = new LinkedHashSet<>();
        rows.add(rowWithAmount);
        rows.add(rowNullAmount);

        Orders orderAll = new Orders(10L, clientAll, empAll, rows, true);
        assertEquals(10L, orderAll.getId());
        assertEquals(clientAll, orderAll.getClient());
        assertEquals(empAll, orderAll.getEmployee());
        assertEquals(rows, orderAll.getOrderRowSet());
        assertTrue(orderAll.getApproved());
        assertEquals(BigDecimal.valueOf(100), orderAll.getAmount());

        Orders orderSetterCheck = new Orders();
        orderSetterCheck.setId(11L);
        orderSetterCheck.setClient(clientAll);
        orderSetterCheck.setEmployee(empAll);
        orderSetterCheck.setOrderRowSet(null);
        orderSetterCheck.setApproved(false);
        assertEquals(11L, orderSetterCheck.getId());
        assertEquals(clientAll, orderSetterCheck.getClient());
        assertEquals(empAll, orderSetterCheck.getEmployee());
        assertEquals(null, orderSetterCheck.getOrderRowSet());
        assertEquals(false, orderSetterCheck.getApproved());
        assertEquals(BigDecimal.ZERO, orderSetterCheck.getAmount());
    }
}