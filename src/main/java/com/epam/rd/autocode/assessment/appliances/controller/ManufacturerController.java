package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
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
@RequestMapping("/manufacturers")
@RequiredArgsConstructor
public class ManufacturerController {

    private final ManufacturerService manufacturerService;

    @GetMapping
    public String listManufacturers(Model model) {
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "manufacture/manufacturers";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("manufacturer", new ManufacturerDto());
        return "manufacture/newManufacturer";
    }

    @PostMapping("/add-manufacturer")
    public String addManufacturer(@Valid @ModelAttribute("manufacturer") ManufacturerDto manufacturerDto,
                                  BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "manufacture/newManufacturer";
        }
        Manufacturer manufacturer = toEntity(manufacturerDto);
        manufacturerService.save(manufacturer);
        return "redirect:/manufacturers";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Manufacturer existing = manufacturerService.findById(id);
        ManufacturerDto dto = ManufacturerDto.builder()
                .id(existing.getId())
                .name(existing.getName())
                .build();
        model.addAttribute("manufacturer", dto);
        return "manufacture/newManufacturer";
    }

    @PostMapping("/{id}/edit")
    public String updateManufacturer(@PathVariable("id") Long id,
                                     @Valid @ModelAttribute("manufacturer") ManufacturerDto manufacturerDto,
                                     BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            manufacturerDto.setId(id);
            return "manufacture/newManufacturer";
        }
        manufacturerDto.setId(id);
        manufacturerService.save(toEntity(manufacturerDto));
        return "redirect:/manufacturers";
    }

    @GetMapping("/{id}/delete")
    public String deleteManufacturer(@PathVariable("id") Long id) {
        manufacturerService.deleteById(id);
        return "redirect:/manufacturers";
    }

    private Manufacturer toEntity(ManufacturerDto dto) {
        Manufacturer manufacturer = new Manufacturer();
        manufacturer.setId(dto.getId());
        manufacturer.setName(dto.getName());
        return manufacturer;
    }
}