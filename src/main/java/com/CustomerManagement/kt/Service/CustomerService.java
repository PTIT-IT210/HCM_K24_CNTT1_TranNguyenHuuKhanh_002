package com.CustomerManagement.kt.Service;

import com.CustomerManagement.kt.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CustomerService {

    private final List<Customer> customers = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Customer> findAll() {
        return new ArrayList<>(customers);
    }

    public void save(Customer customer) {
        customer.setId(idGenerator.getAndIncrement());
        customers.add(customer);
    }

    public Customer findById(Long id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void update(Customer customer) {
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getId().equals(customer.getId())) {
                customers.set(i, customer);
                return;
            }
        }
    }

    public void delete(Long id) {
        customers.removeIf(c -> c.getId().equals(id));
    }

    public boolean existsByEmail(String email) {
        return customers.stream()
                .anyMatch(c -> c.getEmail().equalsIgnoreCase(email));
    }

    public boolean existsByEmailAndNotId(String email, Long id) {
        return customers.stream()
                .anyMatch(c ->
                        c.getEmail().equalsIgnoreCase(email)
                                && !c.getId().equals(id));
    }

    public List<Customer> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String lowerKeyword = keyword.toLowerCase();
        return customers.stream()
                .filter(c ->
                        c.getFullName().toLowerCase().contains(lowerKeyword)
                                || c.getPhone().contains(keyword))
                .toList();
    }
}