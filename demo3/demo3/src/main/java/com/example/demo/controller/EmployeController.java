package com.example.demo.controller;

import com.example.demo.model.Employe;
import com.example.demo.model.Poste;
import com.example.demo.service.EmployeService;
import com.example.demo.service.PosteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/employes")
public class EmployeController {

    @Autowired
    private EmployeService employeService;
    @Autowired
    private PosteService posteService;

    private Pageable unpaged() {
        return PageRequest.of(0, Integer.MAX_VALUE, Sort.by("id").ascending());
    }
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Employe> employePage = employeService.getAllEmployes(pageable);

        model.addAttribute("employes", employePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", employePage.getTotalPages());
        model.addAttribute("totalItems", employePage.getTotalElements());
        model.addAttribute("size", size);
        model.addAttribute("postes", posteService.findAll(PageRequest.of(0, Integer.MAX_VALUE, Sort.by("id").ascending())).getContent());
        return "employes/list";
    }
    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) String surname,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer posteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Employe> employePage;

        boolean hasSurname = surname != null && !surname.trim().isEmpty();
        boolean hasName = name != null && !name.trim().isEmpty();

        if (hasSurname) {
            employePage = employeService.findBySurnameContainingIgnoreCase(surname, pageable);
        } else if (hasName) {
            employePage = employeService.findByNameContainingIgnoreCase(name, pageable);  // ✅ Теперь с pageable
        } else if (posteId != null) {
            employePage = employeService.findEmployesByPosteId(posteId, pageable);
        } else {
            employePage = employeService.getAllEmployes(pageable);
        }

        model.addAttribute("searchSurname", surname);
        model.addAttribute("searchName", name);
        model.addAttribute("searchPosteId", posteId);
        model.addAttribute("employes", employePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", employePage.getTotalPages());
        model.addAttribute("totalItems", employePage.getTotalElements());
        model.addAttribute("postes", posteService.findAll(unpaged()).getContent());

        return "employes/list";
    }
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("employe", new Employe());
        model.addAttribute("postes", posteService.findAll(Pageable.unpaged()).getContent());
        return "employes/create";
    }
    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model) {
        Employe employe = employeService.getEmployeById(id)
                .orElseThrow(() -> new RuntimeException("Сотрудник не найден"));
        model.addAttribute("employe", employe);
        return "employes/view";
    }

    @PostMapping
    public String create(@ModelAttribute Employe employe, @RequestParam(required = false) List<Integer> posteIds) {
        if (posteIds != null && !posteIds.isEmpty()) {
            List<Poste> postes = posteService.findAllById(posteIds);
            employe.setPostes(postes);
        }
        employeService.createEmploye(employe);
        return "redirect:/employes";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Integer id, Model model) {
        Employe employe = employeService.getEmployeById(id)
                .orElseThrow(() -> new RuntimeException("Сотрудник не найден"));
        model.addAttribute("employe", employe);
        model.addAttribute("postes", posteService.findAll(Pageable.unpaged()).getContent());
        return "employes/edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id, @ModelAttribute Employe employe,
                         @RequestParam(value = "posteIds", required = false) List<Integer> posteIds, RedirectAttributes redirectAttributes) {
        try {
            if (posteIds != null && !posteIds.isEmpty()) {
                List<Poste> postes = new ArrayList<>();
                for (Integer posteId : posteIds) {
                    Poste poste = posteService.findById(posteId)
                            .orElseThrow(() -> new RuntimeException("Должность не найдена: " + posteId));
                    postes.add(poste);
                }
                employe.setPostes(postes);
            } else {
                employe.setPostes(new ArrayList<>());
            }

            employeService.updateEmploye(id, employe);
            redirectAttributes.addFlashAttribute("success", "Сотрудник успешно обновлен");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/employes/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id) {
        employeService.deleteEmploye(id);
        return "redirect:/employes";
    }


}