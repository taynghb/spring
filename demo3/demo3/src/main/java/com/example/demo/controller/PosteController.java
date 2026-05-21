package com.example.demo.controller;

import com.example.demo.model.Account;
import com.example.demo.model.Employe;
import com.example.demo.model.Poste;
import com.example.demo.service.AccountService;
import com.example.demo.service.EmployeService;
import com.example.demo.service.PosteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/postes")
public class PosteController {

    @Autowired
    private PosteService posteService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private EmployeService employeService;

    private Pageable unpaged() {
        return PageRequest.of(0, Integer.MAX_VALUE, Sort.by("id").ascending());
    }

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Poste> postePage = posteService.findAll(pageable);

        model.addAttribute("postes", postePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", postePage.getTotalPages());
        model.addAttribute("totalItems", postePage.getTotalElements());
        model.addAttribute("size", size);

        return "postes/list";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) Integer ID_post,
            @RequestParam(required = false) String title_post,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Poste> postePage;

        if (ID_post != null) {
            Optional<Poste> optionalPoste = posteService.findById(ID_post);
            if (optionalPoste.isPresent()) {
                postePage = new PageImpl<>(List.of(optionalPoste.get()), pageable, 1);
            } else {
                postePage = Page.empty(pageable);
            }
        } else if (title_post != null && !title_post.isEmpty()) {
            postePage = posteService.searchByTitle(title_post, pageable);
        } else {
            postePage = posteService.findAll(pageable);
        }

        model.addAttribute("postes", postePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", postePage.getTotalPages());
        model.addAttribute("totalItems", postePage.getTotalElements());
        model.addAttribute("size", size);

        return "postes/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("poste", new Poste());
        return "postes/create";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute Poste poste,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.poste", bindingResult);
            redirectAttributes.addFlashAttribute("poste", poste);
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, исправьте ошибки в форме");
            return "redirect:/postes/new";
        }

        posteService.createPoste(poste);
        redirectAttributes.addFlashAttribute("success", "Должность успешно создана");
        return "redirect:/postes";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model) {
        Poste poste = posteService.findByIdWithEmployes(id)
                .orElseThrow(() -> new RuntimeException("Должность не найдена"));
        model.addAttribute("poste", poste);
        return "postes/view";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @ModelAttribute Poste poste,
                         RedirectAttributes redirectAttributes) {
        try {
            posteService.updatePoste(id, poste);
            redirectAttributes.addFlashAttribute("success", "Должность успешно обновлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/postes/" + id;
    }

    @GetMapping("/{id}/accounts")
    public String viewAccounts(@PathVariable Integer id,
                               Model model,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size) {
        Poste poste = posteService.findById(id)
                .orElseThrow(() -> new RuntimeException("Должность не найдена"));

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Account> accounts = accountService.findByPosteId(id, pageable);

        model.addAttribute("poste", poste);
        model.addAttribute("accounts", accounts.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", accounts.getTotalPages());

        return "postes/accounts";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Integer id, Model model) {
        Poste poste = posteService.findById(id)
                .orElseThrow(() -> new RuntimeException("Должность не найдена"));
        model.addAttribute("poste", poste);
        return "postes/edit";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            // ✅ Исправлено: используем unpaged()
            Page<Account> accounts = accountService.findByPosteId(id, unpaged());

            if (!accounts.isEmpty()) {
                redirectAttributes.addFlashAttribute("error",
                        "Невозможно удалить должность! С ней связано " +
                                accounts.getTotalElements() + " аккаунтов.");
                return "redirect:/postes";
            }

            // Проверяем также сотрудников
            List<Employe> employes = employeService.findEmployesListByPosteId(id);
            if (!employes.isEmpty()) {
                redirectAttributes.addFlashAttribute("error",
                        "Невозможно удалить должность! С ней связано " +
                                employes.size() + " сотрудников.");
                return "redirect:/postes";
            }

            posteService.deletePoste(id);
            redirectAttributes.addFlashAttribute("success", "Должность успешно удалена");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }

        return "redirect:/postes";
    }
}