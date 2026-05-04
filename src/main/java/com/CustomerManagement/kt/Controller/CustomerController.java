package com.CustomerManagement.kt.Controller;

import com.CustomerManagement.kt.Service.CustomerService;
import com.CustomerManagement.kt.model.Customer;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public String list(
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model
    ) {
        if (keyword != null && !keyword.isBlank()) {
            model.addAttribute("customers", customerService.search(keyword));
        } else {
            model.addAttribute("customers", customerService.findAll());
        }

        model.addAttribute("keyword", keyword);
        return "customer-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "customer-form";
    }

    @PostMapping("/add")
    public String add(
            @Valid @ModelAttribute("customer") Customer customer,
            BindingResult result
    ) {
        if (customerService.existsByEmail(customer.getEmail())) {
            result.rejectValue("email", "error.customer", "Email đã tồn tại");
        }

        if (result.hasErrors()) {
            return "customer-form";
        }

        customerService.save(customer);
        return "redirect:/customers";
    }

    @GetMapping("/edit/{id}")
    public String showEdit(
            @PathVariable("id") Long id,
            Model model
    ) {
        model.addAttribute("customer", customerService.findById(id));
        return "customer-edit";
    }

    @PostMapping("/edit")
    public String edit(
            @Valid @ModelAttribute("customer") Customer customer,
            BindingResult result
    ) {
        if (customerService.existsByEmailAndNotId(customer.getEmail(), customer.getId())) {
            result.rejectValue("email", "error.customer", "Email đã tồn tại");
        }

        if (result.hasErrors()) {
            return "customer-edit";
        }

        customerService.update(customer);
        return "redirect:/customers";
    }

    @GetMapping("/delete/{id}")
    public String delete(
            @PathVariable("id") Long id
    ) {
        customerService.delete(id);
        return "redirect:/customers";
    }
}