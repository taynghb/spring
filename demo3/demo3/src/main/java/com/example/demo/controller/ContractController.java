package com.example.demo.controller;

import com.example.demo.model.Contract;
import com.example.demo.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/contracts")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Contract> contractPage = contractService.findAll(pageable);

        model.addAttribute("contracts", contractPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", contractPage.getTotalPages());
        model.addAttribute("totalItems", contractPage.getTotalElements());

        return "contracts/list";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) Integer keyInterest,
            @RequestParam(required = false) Integer term,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Contract> contractPage;

        if (keyInterest != null || term != null) {
            contractPage = contractService.searchByKeyInterestAndTerm(keyInterest, term, pageable);
            model.addAttribute("searchKeyInterest", keyInterest);
            model.addAttribute("searchTerm", term);
        } else if (minAmount != null || maxAmount != null) {
            contractPage = contractService.searchByAmountRange(minAmount, maxAmount, pageable);
            model.addAttribute("searchMinAmount", minAmount);
            model.addAttribute("searchMaxAmount", maxAmount);
        } else {
            contractPage = contractService.findAll(pageable);
        }

        model.addAttribute("contracts", contractPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", contractPage.getTotalPages());
        model.addAttribute("totalItems", contractPage.getTotalElements());

        return "contracts/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("contract", new Contract());
        return "contracts/create";
    }
    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model) {
        contractService.findById(id).ifPresent(contract -> model.addAttribute("contract", contract));
        return "contracts/view";
    }

    @PostMapping
    public String create(@ModelAttribute Contract contract) {
        contractService.save(contract);
        return "redirect:/contracts";
    }


    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        contractService.findById(id).ifPresent(contract -> model.addAttribute("contract", contract));
        return "contracts/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id, @ModelAttribute Contract contract) {
        contract.setId(id);
        contractService.save(contract);
        return "redirect:/contracts";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id) {
        contractService.deleteById(id);
        return "redirect:/contracts";
    }
}