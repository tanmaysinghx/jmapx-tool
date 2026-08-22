package com.example;

public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    public Customer handleRequest(String id) {
        return customerService.findCustomer(id);
    }
}
