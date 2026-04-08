package com.example.demo.service;

import com.example.demo.model.Account;
import com.example.demo.model.Employee;
import com.example.demo.repo.AccountRepository;
import com.example.demo.repo.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final EmployeeRepository employeeRepository;

    // CREATE
    public Account createAccount(Account account) {
        Long empId = account.getEmployee().getId();

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        account.setEmployee(employee);

        return accountRepository.save(account);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public Account updateAccount(Long id, Account updatedAccount) {

        Account account = getAccountById(id);

        account.setPrice(updatedAccount.getPrice());
        account.setEffectiveDate(updatedAccount.getEffectiveDate());

        if (updatedAccount.getEmployee() != null) {
            Long empId = updatedAccount.getEmployee().getId();

            Employee employee = employeeRepository.findById(empId)
                    .orElseThrow(() -> new RuntimeException("Employee not found"));

            account.setEmployee(employee);
        }

        return accountRepository.save(account);
    }

    // DELETE
    public void deleteAccount(Long id) {
        Account account = getAccountById(id);
        accountRepository.delete(account);
    }
}
