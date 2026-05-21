package com.example.demo.controller;

import com.example.demo.model.Client;
import com.example.demo.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
public class ClientController {

    @Autowired
    private ClientService clientService;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Client> clientPage = clientService.findAll(pageable);

        model.addAttribute("clients", clientPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", clientPage.getTotalPages());
        model.addAttribute("totalItems", clientPage.getTotalElements());

        return "clients/list";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Client> clientPage;

        if (fullName != null && !fullName.isEmpty() && phoneNumber != null && !phoneNumber.isEmpty()) {
            clientPage = clientService.searchByFullNameAndPhoneNumber(fullName, phoneNumber, pageable);
            model.addAttribute("searchFullName", fullName);
            model.addAttribute("searchPhoneNumber", phoneNumber);
        } else if (fullName != null && !fullName.isEmpty()) {
            clientPage = clientService.searchByFullName(fullName, pageable);
            model.addAttribute("searchFullName", fullName);
        } else if (phoneNumber != null && !phoneNumber.isEmpty()) {
            clientPage = clientService.searchByPhoneNumber(phoneNumber, pageable);
            model.addAttribute("searchPhoneNumber", phoneNumber);
        } else {
            clientPage = clientService.findAll(pageable);
        }

        model.addAttribute("clients", clientPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", clientPage.getTotalPages());
        model.addAttribute("totalItems", clientPage.getTotalElements());

        return "clients/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("client", new Client());
        return "clients/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("client") Client client,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "clients/create";
        }

        try {
            clientService.save(client);
            redirectAttributes.addFlashAttribute("successMessage", "Клиент успешно создан");
            return "redirect:/clients";
        } catch (Exception e) {
            if (e.getMessage().contains("phone_number") || e.getMessage().contains("Unique")) {
                bindingResult.rejectValue("phoneNumber", "error.client", "Клиент с таким номером телефона уже существует");
            } else {
                bindingResult.rejectValue("fullName", "error.client", "Ошибка при сохранении: " + e.getMessage());
            }
            return "clients/create";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        return clientService.findById(id)
                .map(client -> {
                    model.addAttribute("client", client);
                    return "clients/edit";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Клиент не найден");
                    return "redirect:/clients";
                });
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("client") Client client,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "clients/edit";
        }
        try {
            client.setId(id);
            clientService.save(client);
            redirectAttributes.addFlashAttribute("successMessage", "Клиент успешно обновлен");
            return "redirect:/clients";
        } catch (Exception e) {
            if (e.getMessage().contains("phone_number") || e.getMessage().contains("Unique")) {
                bindingResult.rejectValue("phoneNumber", "error.client", "Клиент с таким номером телефона уже существует");
            } else {
                bindingResult.rejectValue("fullName", "error.client", "Ошибка при обновлении: " + e.getMessage());
            }
            return "clients/edit";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        return clientService.findById(id)
                .map(client -> {
                    model.addAttribute("client", client);
                    return "clients/view";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Клиент не найден");
                    return "redirect:/clients";
                });
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            clientService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Клиент успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении клиента: " + e.getMessage());
        }
        return "redirect:/clients";
    }
}