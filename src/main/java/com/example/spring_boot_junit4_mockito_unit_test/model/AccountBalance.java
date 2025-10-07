package com.example.spring_boot_junit4_mockito_unit_test.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class AccountBalance {

    private @Id
    @GeneratedValue Long id;
    private String customerId;
    private Double accountBalance;

    public AccountBalance() {
    }

    public AccountBalance(String customerId, Double accountBalance) {
        this.customerId = customerId;
        this.accountBalance = accountBalance;
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public Double getAccountBalance() {
        return accountBalance;
    }

    public void setAccountBalance(Double accountBalance) {
        this.accountBalance = accountBalance;
    }

    @Override
    public String toString() {
        return "AccountBalance{" +
                "id=" + id +
                ", customerId='" + customerId + '\'' +
                ", accountBalance=" + accountBalance +
                '}';
    }
}
