package com.example.spring_boot_junit4_mockito_unit_test.service;


import com.example.spring_boot_junit4_mockito_unit_test.model.AccountBalance;
import com.example.spring_boot_junit4_mockito_unit_test.repository.AtmAppRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;


@RunWith(MockitoJUnitRunner.class)
public class AtmAppServiceTest {

    @Mock
    private AtmAppRepository atmAppRepository;

    @InjectMocks
    private AtmAppService atmAppService;

    private static final String CUSTOMER_ID = "12345";

    @Before
    public void setUp() {
    }

    // ==================== PARA ÇEKME İŞLEMLERİ ====================

    //Test 1: Başarılı para çekme işlemi
    @Test
    public void testWithdrawMoney_Successful() {
        // GIVEN - Test verileri
        Double initialBalance = 10000.0;
        Double withdrawAmount = 5000.0;
        Double expectedBalance = 5000.0;

        AccountBalance accountBalance = new AccountBalance(CUSTOMER_ID, initialBalance);
        when(atmAppRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(accountBalance));
        when(atmAppRepository.save(any(AccountBalance.class))).thenReturn(accountBalance);

        // WHEN
        Double actualBalance = atmAppService.withdrawMoney(CUSTOMER_ID, withdrawAmount);

        // THEN
        assertNotNull("Bakiye null olmamalıdır", actualBalance);
        assertEquals("Güncel bakiye beklenen değerde olmalıdır", expectedBalance, actualBalance);
        verify(atmAppRepository, times(1)).findByCustomerId(CUSTOMER_ID);
        verify(atmAppRepository, times(1)).save(any(AccountBalance.class));
    }

    // Test 2: Hesaptaki bakiyeden fazla para çekme,
    // Yetersiz bakiye ile para çekme denemesi
    @Test
    public void testWithdrawMoney_FailInsufficientBalance() {
        // GIVEN - Test verileri
        Double initialBalance = 1000.0;
        Double withdrawAmount = 5000.0;

        AccountBalance accountBalance = new AccountBalance(CUSTOMER_ID, initialBalance);
        when(atmAppRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(accountBalance));

        // WHEN & THEN
        try {
            atmAppService.withdrawMoney(CUSTOMER_ID, withdrawAmount);
            fail("IllegalArgumentException fırlatılmalıydı");
        } catch (IllegalArgumentException e) {
            assertTrue("Hata mesajı yetersiz bakiye içermelidir",
                    e.getMessage().contains("Yetersiz bakiye"));
            verify(atmAppRepository, times(1)).findByCustomerId(CUSTOMER_ID);
            verify(atmAppRepository, never()).save(any(AccountBalance.class));
        }
    }

    // Test 3: Sıfır miktar ile para çekme denemesi
    @Test
    public void testWithdrawMoney_FailZeroAmount() {
        // GIVEN - Test verisi
        Double withdrawAmount = 0.0;

        // WHEN & THEN
        try {
            atmAppService.withdrawMoney(CUSTOMER_ID, withdrawAmount);
            fail("IllegalArgumentException fırlatılmalıydı");
        } catch (IllegalArgumentException e) {
            assertTrue("Hata mesajı sıfırdan büyük olmalı uyarısı içermelidir",
                    e.getMessage().contains("sıfırdan büyük olmalıdır"));
            verify(atmAppRepository, never()).findByCustomerId(anyString());
            verify(atmAppRepository, never()).save(any(AccountBalance.class));
        }
    }

    //Test 4: Günlük limit aşımı ile para çekme denemesi
    // Maksimum 7500 TL limitini aşan çekme
    @Test
    public void testWithdrawMoney_FailDailyLimitExceeded() {
        // GIVEN - Test verisi
        Double withdrawAmount = 8000.0;

        // WHEN & THEN
        try {
            atmAppService.withdrawMoney(CUSTOMER_ID, withdrawAmount);
            fail("IllegalArgumentException fırlatılmalıydı");
        } catch (IllegalArgumentException e) {
            assertTrue("Hata mesajı günlük limit aşımı uyarısı içermelidir",
                    e.getMessage().contains("Günlük para çekme limiti aşıldı"));
            assertTrue("Hata mesajı maksimum limit bilgisi içermelidir",
                    e.getMessage().contains("7500"));
            verify(atmAppRepository, never()).findByCustomerId(anyString());
            verify(atmAppRepository, never()).save(any(AccountBalance.class));
        }
    }

    // ==================== PARA YATIRMA İŞLEMLERİ ====================

    //Test 5: Başarılı para yatırma işlemi
    // Kural 5-50000 TL arası geçerli miktar ile para yatırma
    @Test
    public void testDepositMoney_SuccessfulScenario() {
        // GIVEN - Test verileri
        Double initialBalance = 5000.0;
        Double depositAmount = 1000.0;
        Double expectedBalance = 6000.0;

        AccountBalance accountBalance = new AccountBalance(CUSTOMER_ID, initialBalance);
        when(atmAppRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(accountBalance));
        when(atmAppRepository.save(any(AccountBalance.class))).thenReturn(accountBalance);

        // WHEN
        Double actualBalance = atmAppService.depositMoney(CUSTOMER_ID, depositAmount);

        // THEN
        assertNotNull("Bakiye null olmamalıdır", actualBalance);
        assertEquals("Güncel bakiye beklenen değerde olmalıdır", expectedBalance, actualBalance);
        verify(atmAppRepository, times(1)).findByCustomerId(CUSTOMER_ID);
        verify(atmAppRepository, times(1)).save(any(AccountBalance.class));
    }

    //Test 6: Sıfır miktar ile para yatırma denemesi
    @Test
    public void testDepositMoney_FailZeroAmount() {
        // GIVEN - Test verileri hazırlanır
        Double depositAmount = 0.0;

        // WHEN & THEN - Exception fırlatılması beklenir
        try {
            atmAppService.depositMoney(CUSTOMER_ID, depositAmount);
            fail("IllegalArgumentException fırlatılmalıydı");
        } catch (IllegalArgumentException e) {
            assertTrue("Hata mesajı sıfırdan büyük olmalı uyarısı içermelidir",
                    e.getMessage().contains("sıfırdan büyük olmalıdır"));
            verify(atmAppRepository, never()).findByCustomerId(anyString());
            verify(atmAppRepository, never()).save(any(AccountBalance.class));
        }
    }

    // Test 7: Tek seferde limit üstünde para yatırma denemesi
    // 50000 TL üzerinde para yatırma
    @Test
    public void testDepositMoney_FailMaximumLimitExceeded() {
        // GIVEN
        Double depositAmount = 60000.0;

        // WHEN & THEN
        try {
            atmAppService.depositMoney(CUSTOMER_ID, depositAmount);
            fail("IllegalArgumentException fırlatılmalıydı");
        } catch (IllegalArgumentException e) {
            assertTrue("Hata mesajı maksimum limit uyarısı içermelidir",
                    e.getMessage().contains("Maksimum yatırılabilecek miktar"));
            assertTrue("Hata mesajı maksimum limit bilgisi içermelidir",
                    e.getMessage().contains("50000"));
            verify(atmAppRepository, never()).findByCustomerId(anyString());
            verify(atmAppRepository, never()).save(any(AccountBalance.class));
        }
    }
}
