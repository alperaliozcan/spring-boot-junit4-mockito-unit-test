package com.example.spring_boot_junit4_mockito_unit_test.config;

import com.example.spring_boot_junit4_mockito_unit_test.model.AccountBalance;
import com.example.spring_boot_junit4_mockito_unit_test.repository.AtmAppRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtmCustomerDBLoad {
    @Bean
    CommandLineRunner initDatabase(AtmAppRepository repository) {

        return args -> {
            repository.save(new AccountBalance("123450", 155000.00));
            repository.save(new AccountBalance("123451", 4500.00));
        };
    }
}
