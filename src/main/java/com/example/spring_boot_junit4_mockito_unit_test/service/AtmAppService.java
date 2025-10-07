package com.example.spring_boot_junit4_mockito_unit_test.service;


import com.example.spring_boot_junit4_mockito_unit_test.model.AccountBalance;
import com.example.spring_boot_junit4_mockito_unit_test.repository.AtmAppRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AtmAppService {

    private static final Double MAX_WITHDRAW_LIMIT = 7500.0;
    private static final Double MIN_DEPOSIT_AMOUNT = 5.0;
    private static final Double MAX_DEPOSIT_AMOUNT = 50000.0;

    @Autowired
    private AtmAppRepository atmAppRepository;

    public Double withdrawMoney(String customerId, Double amount) {
        // Sıfır veya negatif miktar kontrolü
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Çekilecek miktar sıfırdan büyük olmalıdır");
        }

        // Günlük limit kontrolü
        if (amount > MAX_WITHDRAW_LIMIT) {
            throw new IllegalArgumentException("Günlük para çekme limiti aşıldı. Maksimum: " + MAX_WITHDRAW_LIMIT + " TL");
        }

        // Müşteri hesap bakiyesini getir
        Optional<AccountBalance> accountBalance = atmAppRepository.findByCustomerId(customerId);
        if (accountBalance == null) {
            throw new IllegalArgumentException("Müşteri bulunamadı: " + customerId);
        }

        // Yetersiz bakiye kontrolü
        if (accountBalance.get().getAccountBalance() < amount) {
            throw new IllegalArgumentException("Yetersiz bakiye. Mevcut bakiye: " + accountBalance.get().getAccountBalance() + " TL");
        }

        // Para çekme işlemi
        AccountBalance account = accountBalance.get();
        Double newBalance = account.getAccountBalance() - amount;
        account.setAccountBalance(newBalance);
        atmAppRepository.save(account);

        return newBalance;
    }

    public Double depositMoney(String customerId, Double amount) {
        // Sıfır veya negatif miktar kontrolü
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Yatırılacak miktar sıfırdan büyük olmalıdır");
        }

        // Minimum miktar kontrolü
        if (amount < MIN_DEPOSIT_AMOUNT) {
            throw new IllegalArgumentException("Minimum yatırılabilecek miktar: " + MIN_DEPOSIT_AMOUNT + " TL");
        }

        // Maksimum miktar kontrolü
        if (amount > MAX_DEPOSIT_AMOUNT) {
            throw new IllegalArgumentException("Maksimum yatırılabilecek miktar: " + MAX_DEPOSIT_AMOUNT + " TL");
        }

        // Müşteri hesap bakiyesini getir
        Optional<AccountBalance> accountBalance = atmAppRepository.findByCustomerId(customerId);
        if (accountBalance.isEmpty()) {
            throw new IllegalArgumentException("Müşteri bulunamadı: " + customerId);
        }

        // Para yatırma işlemi
        AccountBalance account = accountBalance.get();
        Double newBalance = account.getAccountBalance() + amount;
        account.setAccountBalance(newBalance);
        atmAppRepository.save(account);

        return newBalance;
    }
}
