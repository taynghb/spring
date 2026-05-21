package com.example.demo.controller;

import com.example.demo.model.Passport;
import com.example.demo.model.Client;
import com.example.demo.service.PassportService;
import com.example.demo.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.text.SimpleDateFormat;
import java.util.Date;

@Controller
@RequestMapping("/passports")
public class PassportController {

    @Autowired
    private PassportService passportService;

    @Autowired
    private ClientService clientService;

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateFormat.setLenient(false);
        binder.registerCustomEditor(Date.class, new CustomDateEditor(dateFormat, true));
    }

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Passport> passportPage = passportService.getAllPassports(pageable);

        model.addAttribute("passports", passportPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", passportPage.getTotalPages());
        model.addAttribute("totalItems", passportPage.getTotalElements());
        model.addAttribute("size", size);

        return "passports/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Passport passport = new Passport();
        passport.setDate_passport(new Date());
        model.addAttribute("passport", passport);
        model.addAttribute("clients", clientService.findAll(PageRequest.of(0, 100)).getContent());
        return "passports/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("passport") Passport passport,
                         @RequestParam(required = false) Integer clientId,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("clients", clientService.findAll(PageRequest.of(0, 100)).getContent());
            return "passports/create";
        }

        try {
            if (clientId != null) {
                Client client = clientService.findById(clientId)
                        .orElseThrow(() -> new RuntimeException("Клиент не найден"));
                passport.setClient(client);
            }
            if (passport.getDate_passport() == null) {
                passport.setDate_passport(new Date());
            }

            passportService.createPassport(passport);
            redirectAttributes.addFlashAttribute("successMessage", "Паспорт успешно создан");
            return "redirect:/passports";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при создании: " + e.getMessage());
            return "redirect:/passports/new";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model) {
        Passport passport = passportService.getPassportById(id)
                .orElseThrow(() -> new RuntimeException("Паспорт не найден"));
        model.addAttribute("passport", passport);
        return "passports/view";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Integer id, Model model) {
        Passport passport = passportService.getPassportById(id)
                .orElseThrow(() -> new RuntimeException("Паспорт не найден"));
        model.addAttribute("passport", passport);
        model.addAttribute("clients", clientService.findAll(PageRequest.of(0, 100)).getContent());
        return "passports/edit";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("passport") Passport passport,
                         @RequestParam(required = false) Integer clientId,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("clients", clientService.findAll(PageRequest.of(0, 100)).getContent());
            return "passports/edit";
        }

        try {
            if (clientId != null) {
                Client client = clientService.findById(clientId)
                        .orElseThrow(() -> new RuntimeException("Клиент не найден"));
                passport.setClient(client);
            }
            passportService.updatePassport(id, passport);
            redirectAttributes.addFlashAttribute("successMessage", "Паспорт успешно обновлен");
            return "redirect:/passports/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при обновлении: " + e.getMessage());
            return "redirect:/passports/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            passportService.deletePassport(id);
            redirectAttributes.addFlashAttribute("successMessage", "Паспорт успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/passports";
    }

    @GetMapping("/search")
    public String searchForm() {
        return "passports/search";
    }

    @PostMapping("/search")
    public String searchBySeriaAndNumber(
            @RequestParam String seria,
            @RequestParam String number,
            RedirectAttributes redirectAttributes) {

        return passportService.getPassportBySeriaAndNumber(seria, number)
                .map(passport -> "redirect:/passports/" + passport.getId())
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Паспорт с серией " + seria + " и номером " + number + " не найден");
                    return "redirect:/passports/search";
                });
    }
}