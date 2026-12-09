package ma.mundiapolis.ebankservice.controllers;

import jakarta.validation.Valid;
import ma.mundiapolis.ebankservice.entities.AccountRequest;
import ma.mundiapolis.ebankservice.entities.BankAccount;
import ma.mundiapolis.ebankservice.services.EbankService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class EbankRestController {
    private final EbankService ebankService;

    public EbankRestController(EbankService ebankService) { this.ebankService = ebankService; }

    @GetMapping
    public List<BankAccount> getAllBankAccounts() { return ebankService.getAllBankAccounts(); }

    @GetMapping("/{id}")
    public BankAccount getBankAccountById(@PathVariable String id) { return ebankService.getBankAccountById(id); }

    @GetMapping("/customer/{customerId}")
    public List<BankAccount> getAccountsByCustomer(@PathVariable Long customerId) {
        return ebankService.getAccountsByCustomer(customerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BankAccount create(@Valid @RequestBody AccountRequest request) { return ebankService.save(request); }

    @PutMapping("/{id}")
    public BankAccount update(@PathVariable String id, @Valid @RequestBody AccountRequest request) {
        return ebankService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) { ebankService.delete(id); }
}
