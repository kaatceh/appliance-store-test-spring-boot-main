package com.epam.rd.autocode.assessment.appliances;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.epam.rd.autocode.assessment.appliances.controller.ClientController;
import com.epam.rd.autocode.assessment.appliances.controller.EmployeeController;
import com.epam.rd.autocode.assessment.appliances.controller.GlobalExceptionHandler;
import com.epam.rd.autocode.assessment.appliances.controller.IndexController;
import com.epam.rd.autocode.assessment.appliances.controller.ManufacturerController;
import com.epam.rd.autocode.assessment.appliances.exception.ExceptionDetails.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.ExceptionDetails.InvalidRequestException;
import com.epam.rd.autocode.assessment.appliances.exception.ExceptionDetails.OperationNotAllowedException;
import com.epam.rd.autocode.assessment.appliances.exception.ExceptionDetails.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

@ExtendWith(MockitoExtension.class)
class SimpleControllersAndExceptionHandlerTest {

    @Mock
    private ManufacturerService manufacturerService;

    @Mock
    private ClientService clientService;

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private IndexController indexController;

    @InjectMocks
    private ManufacturerController manufacturerController;

    @InjectMocks
    private ClientController clientController;

    @InjectMocks
    private EmployeeController employeeController;

    private MockMvc mockMvc;

    @RestController
    static class TestErrorTriggerController {
        @GetMapping("/test-access-denied")
        public String deny() {
            throw new AccessDeniedException("Forbidden");
        }

        @GetMapping("/test-not-found")
        public String notFoundEx() {
            throw new ResourceNotFoundException("Not found");
        }

        @GetMapping("/test-invalid-request")
        public String invalidRequestEx() {
            throw new InvalidRequestException("Invalid request");
        }

        @GetMapping("/test-duplicate")
        public String duplicateEx() {
            throw new DuplicateResourceException("Already exists");
        }

        @GetMapping("/test-not-allowed")
        public String notAllowedEx() {
            throw new OperationNotAllowedException("Not allowed");
        }

        @GetMapping("/test-bind-error")
        public String bindEx() throws BindException {
            throw new BindException(new Object(), "target");
        }

        @GetMapping("/test-response-status")
        public String statusEx() {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Missing");
        }

        @GetMapping("/test-generic-error")
        public String genericEx() {
            throw new RuntimeException("Boom");
        }
    }

    @BeforeEach
    void setUp() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders.standaloneSetup(
                        indexController,
                        manufacturerController,
                        clientController,
                        employeeController,
                        new TestErrorTriggerController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    void shouldReturnIndexView() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void shouldHandleManufacturerCrudAndValidation() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of(new Manufacturer(1L, "Bosch")));
        when(manufacturerService.findById(1L)).thenReturn(new Manufacturer(1L, "Bosch"));
        when(manufacturerService.save(any(Manufacturer.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(get("/manufacturers"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/manufacturers"))
                .andExpect(model().attributeExists("manufacturers"));

        mockMvc.perform(get("/manufacturers/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeExists("manufacturer"));

        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"));

        mockMvc.perform(post("/manufacturers/add-manufacturer")
                        .param("name", "Siemens"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"));

        mockMvc.perform(get("/manufacturers/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeExists("manufacturer"));

        mockMvc.perform(post("/manufacturers/1/edit")
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"));

        mockMvc.perform(post("/manufacturers/1/edit")
                        .param("name", "Bosch Updated"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"));

        mockMvc.perform(get("/manufacturers/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manufacturers"));

        verify(manufacturerService).deleteById(1L);
    }

    @Test
    void shouldHandleClientCrudAndValidation() throws Exception {
        Client client = new Client(1L, "John", "john@example.com", "Pass1!", "4111222233334444");
        when(clientService.findAll()).thenReturn(List.of(client));
        when(clientService.findById(1L)).thenReturn(client);
        when(clientService.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/clients"))
                .andExpect(model().attributeExists("clients"));

        mockMvc.perform(get("/clients/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeExists("client"));

        mockMvc.perform(post("/clients/add-client")
                        .param("name", "")
                        .param("email", "bad-email")
                        .param("password", "weak")
                        .param("card", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"));

        mockMvc.perform(post("/clients/add-client")
                        .param("name", "John")
                        .param("email", "john@example.com")
                        .param("password", "Pass1!")
                        .param("card", "4111222233334444"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));

        mockMvc.perform(get("/clients/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeExists("client"));

        mockMvc.perform(post("/clients/1/edit")
                        .param("name", "")
                        .param("email", "john@example.com")
                        .param("password", "Pass1!")
                        .param("card", "4111222233334444"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"));

        mockMvc.perform(post("/clients/1/edit")
                        .param("name", "John Updated")
                        .param("email", "john@example.com")
                        .param("password", "Pass1!")
                        .param("card", "4111222233334444"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));

        mockMvc.perform(get("/clients/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));

        verify(clientService).deleteById(1L);
    }

    @Test
    void shouldHandleEmployeeCrudAndValidation() throws Exception {
        Employee employee = new Employee(1L, "Anna", "anna@example.com", "Pass1!", "IT");
        when(employeeService.findAll()).thenReturn(List.of(employee));
        when(employeeService.findById(1L)).thenReturn(employee);
        when(employeeService.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/employees"))
                .andExpect(model().attributeExists("employees"));

        mockMvc.perform(get("/employees/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attributeExists("employee"));

        mockMvc.perform(post("/employees/add-employee")
                        .param("name", "")
                        .param("email", "invalid")
                        .param("password", "weak")
                        .param("department", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"));

        mockMvc.perform(post("/employees/add-employee")
                        .param("name", "Anna")
                        .param("email", "anna@example.com")
                        .param("password", "Pass1!")
                        .param("department", "IT"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));

        mockMvc.perform(get("/employees/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attributeExists("employee"));

        mockMvc.perform(post("/employees/1/edit")
                        .param("name", "")
                        .param("email", "anna@example.com")
                        .param("password", "Pass1!")
                        .param("department", "IT"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"));

        mockMvc.perform(post("/employees/1/edit")
                        .param("name", "Anna Updated")
                        .param("email", "anna@example.com")
                        .param("password", "Pass1!")
                        .param("department", "HR"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));

        mockMvc.perform(get("/employees/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));

        verify(employeeService).deleteById(1L);
    }

    @Test
    void shouldHandleExceptionsInGlobalExceptionHandler() throws Exception {
        mockMvc.perform(get("/test-access-denied"))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 403));

        mockMvc.perform(get("/test-not-found"))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 404));

        mockMvc.perform(get("/test-invalid-request"))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 400));

        mockMvc.perform(get("/test-duplicate"))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 409));

        mockMvc.perform(get("/test-not-allowed"))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 422));

        mockMvc.perform(get("/test-bind-error"))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 400));

        mockMvc.perform(get("/test-response-status"))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 404));

        mockMvc.perform(get("/test-generic-error"))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 500));
    }
}