package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EMPLOYEE')")
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public String listClients(Model model) {
        model.addAttribute("clients", clientService.findAll());
        return "client/clients";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("client", new ClientDto());
        return "client/newClient";
    }

    @PostMapping("/add-client")
    public String addClient(@Valid @ModelAttribute("client") ClientDto clientDto,
                            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "client/newClient";
        }
        clientService.save(toEntity(clientDto));
        return "redirect:/clients";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Client existing = clientService.findById(id);
        ClientDto dto = ClientDto.builder()
                .id(existing.getId())
                .name(existing.getName())
                .email(existing.getEmail())
                .password(existing.getPassword())
                .card(existing.getCard())
                .build();
        model.addAttribute("client", dto);
        return "client/newClient";
    }

    @PostMapping("/{id}/edit")
    public String updateClient(@PathVariable("id") Long id,
                               @Valid @ModelAttribute("client") ClientDto clientDto,
                               BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            clientDto.setId(id);
            return "client/newClient";
        }
        clientDto.setId(id);
        clientService.save(toEntity(clientDto));
        return "redirect:/clients";
    }

    @GetMapping("/{id}/delete")
    public String deleteClient(@PathVariable("id") Long id) {
        clientService.deleteById(id);
        return "redirect:/clients";
    }

    private Client toEntity(ClientDto dto) {
        Client client = new Client();
        client.setId(dto.getId());
        client.setName(dto.getName());
        client.setEmail(dto.getEmail());
        client.setPassword(dto.getPassword());
        client.setCard(dto.getCard());
        return client;
    }
}