package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.OrderCreateDto;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrdersController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ApplianceService applianceService;

    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.findAll());
        return "order/orders";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("order", new OrderCreateDto());
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("employees", employeeService.findAll());
        return "order/newOrder";
    }

    @PostMapping("/add-order")
    public String addOrder(@Valid @ModelAttribute("order") OrderCreateDto orderDto,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("clients", clientService.findAll());
            model.addAttribute("employees", employeeService.findAll());
            return "order/newOrder";
        }
        orderService.save(toEntity(orderDto));
        return "redirect:/orders";
    }

    @GetMapping("/{id}/delete")
    public String deleteOrder(@PathVariable("id") Long id) {
        orderService.deleteById(id);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/approved")
    public String approveOrder(@PathVariable("id") Long id) {
        orderService.approveOrder(id);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/unapproved")
    public String unapproveOrder(@PathVariable("id") Long id) {
        orderService.unapproveOrder(id);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/edit")
    public String editOrder(@PathVariable("id") Long id, Model model) {
        Orders order = orderService.findById(id);
        model.addAttribute("order", order);
        model.addAttribute("rows", order.getOrderRowSet());
        return "order/editOrder";
    }

    @GetMapping("/{id}/choice-appliance")
    public String choiceAppliance(@PathVariable("id") Long id, Model model) {
        model.addAttribute("ordersId", id);
        model.addAttribute("appliances", applianceService.findAll());
        return "order/choiceAppliance";
    }

    @PostMapping("/{id}/add-into-order")
    public String addIntoOrderWithPathId(@PathVariable("id") Long id,
                                         @RequestParam("applianceId") Long applianceId,
                                         @RequestParam(value = "numbers", required = false) Long numbers,
                                         @RequestParam(value = "price", required = false) BigDecimal price) {
        orderService.addApplianceToOrder(id, applianceId, numbers, price);
        return "redirect:/orders/" + id + "/edit";
    }

    @PostMapping("/add-into-order")
    public String addIntoOrderWithParamId(@RequestParam("ordersId") Long ordersId,
                                          @RequestParam("applianceId") Long applianceId,
                                          @RequestParam(value = "numbers", required = false) Long numbers,
                                          @RequestParam(value = "price", required = false) BigDecimal price) {
        orderService.addApplianceToOrder(ordersId, applianceId, numbers, price);
        return "redirect:/orders/" + ordersId + "/edit";
    }

    private Orders toEntity(OrderCreateDto dto) {
        Orders order = new Orders();
        order.setId(dto.getId());
        if (dto.getClientId() != null) {
            Client client = clientService.findById(dto.getClientId());
            order.setClient(client);
        }
        if (dto.getEmployeeId() != null) {
            Employee employee = employeeService.findById(dto.getEmployeeId());
            order.setEmployee(employee);
        }
        return order;
    }
}