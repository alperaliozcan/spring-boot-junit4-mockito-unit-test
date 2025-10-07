package com.example.spring_boot_junit4_mockito_unit_test.controller;


import com.example.spring_boot_junit4_mockito_unit_test.service.AtmAppService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/AtmApp", produces = MediaType.APPLICATION_JSON_VALUE)
public class AtmAppController {

    private final AtmAppService atmAppService;

    public AtmAppController(AtmAppService atmAppService) {
        this.atmAppService = atmAppService;
    }

    @PostMapping("/withdrawMoney")
    public Double withdrawMoney(@RequestParam String customerId, @RequestParam Double amount) {
        return atmAppService.withdrawMoney(customerId, amount);
    }

    @PostMapping("/depositMoney")
    public Double depositMoney(@RequestParam String customerId, @RequestParam Double amount) {
        return atmAppService.depositMoney(customerId, amount);
    }
}
