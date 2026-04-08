package com.example.demo.controller;

import com.example.demo.dto.AccountExcelDTO;
import com.example.demo.model.Account;
import com.example.demo.service.AccountService;
import com.example.demo.util.ExcelGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@CrossOrigin
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/saveAccount")
    public Account createAccount(@RequestBody Account account) {
        return accountService.createAccount(account);
    }

    @GetMapping("/getAll")
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/getById/{id}")
    public Account getAccountById(@PathVariable Long id) {
        return accountService.getAccountById(id);
    }

        @PutMapping("/updateAccount/{id}")
    public Account updateAccount(@PathVariable Long id,
                                 @RequestBody Account account) {
        return accountService.updateAccount(id, account);
    }

    @DeleteMapping("/deleteAccount/{id}")
    public String deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return "Account deleted successfully";
    }

        @GetMapping("/downloadAccount")
        public ResponseEntity<byte[]> downloadAccount() {

            // Fetch accounts from your service
            List<Account> accounts = accountService.getAllAccounts();

            // Map Account -> AccountExcelDTO
            List<AccountExcelDTO> accountExcelDataList = accounts.stream()
                    .map(acc -> new AccountExcelDTO(
                            acc.getId(),                     // your 'D' field
                            acc.getEmployee().getName(),    // Employee name
                            acc.getEmployee().getDepartment().getDeptName(), // Department name
                            acc.getPrice(),                 // Price
                            acc.getEffectiveDate()          // Effective Date
                    ))
                    .toList();

            // Generate Excel
            byte[] data = ExcelGenerator.generateExcel(
                    accountExcelDataList,
                    AccountExcelDTO.class,
                    "Account"
            );

            // Return response
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=account.xlsx")
                    .header(HttpHeaders.CONTENT_TYPE,
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(data);
        }
    }
