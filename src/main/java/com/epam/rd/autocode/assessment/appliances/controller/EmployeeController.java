package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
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

@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public String listEmployees(Model model) {
        model.addAttribute("employees", employeeService.findAll());
        return "employee/employees";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("employee", new EmployeeDto());
        return "employee/newEmployee";
    }

    @PostMapping("/add-employee")
    public String addEmployee(@Valid @ModelAttribute("employee") EmployeeDto employeeDto,
                                BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "employee/newEmployee";
        }
        employeeService.save(toEntity(employeeDto));
        return "redirect:/employees";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Employee existing = employeeService.findById(id);
        EmployeeDto dto = EmployeeDto.builder()
                .id(existing.getId())
                .name(existing.getName())
                .email(existing.getEmail())
                .password(existing.getPassword())
                .department(existing.getDepartment())
                .build();
        model.addAttribute("employee", dto);
        return "employee/newEmployee";
    }

    @PostMapping("/{id}/edit")
    public String updateEmployee(@PathVariable("id") Long id,
                                 @Valid @ModelAttribute("employee") EmployeeDto employeeDto,
                                 BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            employeeDto.setId(id);
            return "employee/newEmployee";
        }
        employeeDto.setId(id);
        employeeService.save(toEntity(employeeDto));
        return "redirect:/employees";
    }

    @GetMapping("/{id}/delete")
    public String deleteEmployee(@PathVariable("id") Long id) {
        employeeService.deleteById(id);
        return "redirect:/employees";
    }

    private Employee toEntity(EmployeeDto dto) {
        Employee employee = new Employee();
        employee.setId(dto.getId());
        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setPassword(dto.getPassword());
        employee.setDepartment(dto.getDepartment());
        return employee;
    }
}