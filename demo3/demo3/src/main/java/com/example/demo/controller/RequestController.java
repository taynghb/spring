package com.example.demo.controller;

import com.example.demo.model.Request;
import com.example.demo.service.*;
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

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

@Controller
@RequestMapping("/requests")
public class RequestController {

    @Autowired
    private RequestService requestService;
    @Autowired
    private ClientService clientService;
    @Autowired
    private TitleService titleService;
    @Autowired
    private ContractService contractService;
    @Autowired
    private EmployeService employeService;
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateFormat.setLenient(false);
        binder.registerCustomEditor(Date.class, new CustomDateEditor(dateFormat, true));
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Request> requestPage = requestService.getAllRequests(pageable);

        model.addAttribute("requests", requestPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", requestPage.getTotalPages());
        model.addAttribute("size", size);

        return "requests/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("request", new Request());
        model.addAttribute("clients", clientService.findAll(PageRequest.of(0, 100)));
        model.addAttribute("titles", titleService.getAllTitles(PageRequest.of(0, 100)));
        model.addAttribute("contracts", contractService.findAll(PageRequest.of(0, 100)));
        model.addAttribute("employes", employeService.getAllEmployes(PageRequest.of(0, 100)));
        return "requests/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("request") Request request,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("clients", clientService.findAll(PageRequest.of(0, 100)));
            model.addAttribute("titles", titleService.getAllTitles(PageRequest.of(0, 100)));
            model.addAttribute("contracts", contractService.findAll(PageRequest.of(0, 100)));
            model.addAttribute("employes", employeService.getAllEmployes(PageRequest.of(0, 100)));
            return "requests/form";
        }

        requestService.createRequest(request);
        redirectAttributes.addFlashAttribute("successMessage", "Заявка успешно создана");
        return "redirect:/requests";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        return requestService.getRequestById(id)
                .map(request -> {
                    model.addAttribute("request", request);
                    return "requests/view";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Заявка не найдена");
                    return "redirect:/requests";
                });
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        return requestService.getRequestById(id)
                .map(request -> {
                    model.addAttribute("request", request);
                    model.addAttribute("clients", clientService.findAll(PageRequest.of(0, 100)));
                    model.addAttribute("titles", titleService.getAllTitles(PageRequest.of(0, 100)));
                    model.addAttribute("contracts", contractService.findAll(PageRequest.of(0, 100)));
                    model.addAttribute("employes", employeService.getAllEmployes(PageRequest.of(0, 100)));
                    return "requests/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Заявка не найдена");
                    return "redirect:/requests";
                });
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("request") Request request,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("clients", clientService.findAll(PageRequest.of(0, 100)));
            model.addAttribute("titles", titleService.getAllTitles(PageRequest.of(0, 100)));
            model.addAttribute("contracts", contractService.findAll(PageRequest.of(0, 100)));
            model.addAttribute("employes", employeService.getAllEmployes(PageRequest.of(0, 100)));
            return "requests/form";
        }

        request.setId(id);
        requestService.createRequest(request);
        redirectAttributes.addFlashAttribute("successMessage", "Заявка успешно обновлена");
        return "redirect:/requests";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            requestService.deleteRequest(id);
            redirectAttributes.addFlashAttribute("successMessage", "Заявка успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/requests";
    }
}