package com.example.demo.controller;

import com.example.demo.model.Account;
import com.example.demo.model.Poste;
import com.example.demo.service.AccountService;
import com.example.demo.service.PosteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private PosteService posteService;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model) {

        Sort sort = direction.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() :
                Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Account> accountPage = accountService.findAll(pageable);

        model.addAttribute("accounts", accountPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", accountPage.getTotalPages());
        model.addAttribute("totalItems", accountPage.getTotalElements());
        model.addAttribute("size", Math.min(size, 10));
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        return "accounts/list";
    }
    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer posteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Account> accountPage;

        if ((username != null && !username.isEmpty()) || posteId != null) {
             if (username != null && !username.isEmpty()) {
                accountPage = accountService.findByUsernameContainingIgnoreCase(username, pageable);
            } else {
                accountPage = accountService.findByPosteId(posteId, pageable);
            }

            model.addAttribute("searchUsername", username);
            model.addAttribute("searchPosteId", posteId);
        } else {
            accountPage = accountService.findAll(pageable);
        }

        model.addAttribute("accounts", accountPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", accountPage.getTotalPages());
        model.addAttribute("totalItems", accountPage.getTotalElements());
        model.addAttribute("postes", posteService.findAll(Pageable.unpaged()).getContent());

        return "accounts/list";
    }
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("account", new Account());
        model.addAttribute("postes", posteService.findAll(Pageable.unpaged()));
        return "accounts/create";
    }
    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model) {
        Optional<Account> accountOptional = accountService.findById(id);
        if (accountOptional.isPresent()) {
            model.addAttribute("account", accountOptional.get());
            return "accounts/view";
        } else {
            return "redirect:/accounts?error=notfound";
        }
    }

    @PostMapping
    public String create(@Valid @ModelAttribute Account account,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.account", bindingResult);
            redirectAttributes.addFlashAttribute("account", account);
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, исправьте ошибки в форме");
            return "redirect:/accounts/new";
        } return "redirect:/accounts";
    }


    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        Optional<Account> accountOptional = accountService.findById(id);
        if (accountOptional.isPresent()) {
            model.addAttribute("account", accountOptional.get());
            model.addAttribute("postes", posteService.findAll(Pageable.unpaged()));
            return "accounts/edit";
        } else {
            return "redirect:/accounts?error=notfound";
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id, @ModelAttribute Account account) {
        try {
            accountService.updateAccount(id, account);
            return "redirect:/accounts/" + id + "?success=updated";
        } catch (Exception e) {
            return "redirect:/accounts/" + id + "/edit?error=" + e.getMessage();
        }
    }
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            accountService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Аккаунт удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/accounts";
    }

    @GetMapping("/by-poste/{posteId}")
    public String listByPoste(
            @PathVariable Integer posteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Account> accountPage = accountService.findByPosteId(posteId, pageable);

        Optional<Poste> posteOptional = posteService.findById(posteId);
        if (posteOptional.isPresent()) {
            model.addAttribute("accounts", accountPage.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", accountPage.getTotalPages());
            model.addAttribute("totalItems", accountPage.getTotalElements());
            model.addAttribute("poste", posteOptional.get());
            return "accounts/list-by-poste";
        } else {
            return "redirect:/accounts?error=postenotfound";
        }
    }
}