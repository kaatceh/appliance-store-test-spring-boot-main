package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/appliances")
@RequiredArgsConstructor
public class ApplianceController {

    private final ApplianceService applianceService;
    private final ManufacturerService manufacturerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'CLIENT')")
    public String listAppliances(@RequestParam(name = "keyword", required = false) String keyword,
                                 @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
                                 @RequestParam(name = "sortDir", required = false, defaultValue = "asc") String sortDir,
                                 @RequestParam(name = "page", required = false, defaultValue = "0") int page,
                                 @RequestParam(name = "size", required = false, defaultValue = "5") int size,
                                 Model model) {
        Page<Appliance> appliancePage = applianceService.findPaginated(keyword, sortField, sortDir, page, size);
        model.addAttribute("appliancePage", appliancePage);
        model.addAttribute("appliances", appliancePage.getContent());
        model.addAttribute("currentPage", appliancePage.getNumber());
        model.addAttribute("totalPages", appliancePage.getTotalPages());
        model.addAttribute("totalItems", appliancePage.getTotalElements());
        model.addAttribute("size", size);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        return "appliance/appliances";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showAddForm(Model model) {
        model.addAttribute("appliance", new ApplianceDto());
        populateFormOptions(model);
        return "appliance/newAppliance";
    }

    @PostMapping("/add-appliance")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String addAppliance(@Valid @ModelAttribute("appliance") ApplianceDto applianceDto,
                               BindingResult bindingResult,
                               Model model) {
        if (bindingResult.hasErrors()) {
            populateFormOptions(model);
            return "appliance/newAppliance";
        }
        applianceService.save(toEntity(applianceDto));
        return "redirect:/appliances";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Appliance existing = applianceService.findById(id);
        ApplianceDto dto = ApplianceDto.builder()
                .id(existing.getId())
                .name(existing.getName())
                .category(existing.getCategory())
                .model(existing.getModel())
                .manufacturerId(existing.getManufacturer() != null ? existing.getManufacturer().getId() : null)
                .powerType(existing.getPowerType())
                .characteristic(existing.getCharacteristic())
                .description(existing.getDescription())
                .power(existing.getPower())
                .price(existing.getPrice())
                .build();
        model.addAttribute("appliance", dto);
        populateFormOptions(model);
        return "appliance/newAppliance";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String updateAppliance(@PathVariable("id") Long id,
                                  @Valid @ModelAttribute("appliance") ApplianceDto applianceDto,
                                  BindingResult bindingResult,
                                  Model model) {
        if (bindingResult.hasErrors()) {
            applianceDto.setId(id);
            populateFormOptions(model);
            return "appliance/newAppliance";
        }
        applianceDto.setId(id);
        applianceService.save(toEntity(applianceDto));
        return "redirect:/appliances";
    }

    @GetMapping("/{id}/delete")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String deleteAppliance(@PathVariable("id") Long id) {
        applianceService.deleteById(id);
        return "redirect:/appliances";
    }

    private void populateFormOptions(Model model) {
        model.addAttribute("categories", Category.values());
        model.addAttribute("manufacturers", manufacturerService.findAll());
        model.addAttribute("powerTypes", PowerType.values());
    }

    private Appliance toEntity(ApplianceDto dto) {
        Appliance appliance = new Appliance();
        appliance.setId(dto.getId());
        appliance.setName(dto.getName());
        appliance.setCategory(dto.getCategory());
        appliance.setModel(dto.getModel());
        if (dto.getManufacturerId() != null) {
            Manufacturer manufacturer = manufacturerService.findById(dto.getManufacturerId());
            appliance.setManufacturer(manufacturer);
        }
        appliance.setPowerType(dto.getPowerType());
        appliance.setCharacteristic(dto.getCharacteristic());
        appliance.setDescription(dto.getDescription());
        appliance.setPower(dto.getPower());
        appliance.setPrice(dto.getPrice());
        return appliance;
    }
}