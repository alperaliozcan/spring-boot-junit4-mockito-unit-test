package com.example.spring_boot_junit4_mockito_unit_test.repository;

import com.example.spring_boot_junit4_mockito_unit_test.model.AccountBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface AtmAppRepository  extends JpaRepository<AccountBalance, Long> {
    Optional<AccountBalance> findByCustomerId(String customerId);
}
