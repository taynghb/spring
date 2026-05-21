package com.example.demo.controller;

import com.example.demo.model.Title;
import com.example.demo.service.TitleService;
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
@RequestMapping("/titles")
public class TitleController {

    @Autowired
    private TitleService titleService;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Title> titlePage = titleService.getAllTitles(pageable);

        model.addAttribute("titles", titlePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", titlePage.getTotalPages());
        model.addAttribute("totalItems", titlePage.getTotalElements());
        model.addAttribute("size", size);

        return "titles/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("title", new Title());
        return "titles/form";
    }

    @PostMapping("/new")  // ← ЯВНЫЙ ПУТЬ ДЛЯ СОЗДАНИЯ
    public String create(@Valid @ModelAttribute("title") Title title,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "titles/form";
        }
        titleService.createTitle(title);
        redirectAttributes.addFlashAttribute("successMessage", "Услуга успешно создана");
        return "redirect:/titles";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model) {
        Title title = titleService.getTitleById(id)
                .orElseThrow(() -> new RuntimeException("Услуга не найдена"));
        model.addAttribute("title", title);
        return "titles/view";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Integer id, Model model) {
        Title title = titleService.getTitleById(id)
                .orElseThrow(() -> new RuntimeException("Услуга не найдена"));
        model.addAttribute("title", title);
        return "titles/form";
    }
    @PostMapping("/{id}/update")  // ← ЯВНЫЙ ПУТЬ ДЛЯ ОБНОВЛЕНИЯ
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("title") Title title,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "titles/form";
        }
        title.setId(id);
        titleService.createTitle(title);
        redirectAttributes.addFlashAttribute("successMessage", "Услуга успешно обновлена");
        return "redirect:/titles";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id) {
        titleService.deleteTitle(id);
        return "redirect:/titles";
    }
}