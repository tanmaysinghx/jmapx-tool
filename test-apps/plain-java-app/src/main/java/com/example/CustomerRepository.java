package com.example;

public class CustomerRepository {
    public Customer getById(String id) {
        return new Customer(id, "John Doe");
    }
}
