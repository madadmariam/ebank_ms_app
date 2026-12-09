package ma.mundiapolis.ebankservice.services;

import ma.mundiapolis.ebankservice.entities.AccountRequest;
import ma.mundiapolis.ebankservice.entities.BankAccount;
import ma.mundiapolis.ebankservice.feign.CustomerRestClient;
import ma.mundiapolis.ebankservice.model.Customer;
import ma.mundiapolis.ebankservice.repository.BankAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class EbankService {
    private final BankAccountRepository accountRepository;
    private final CustomerRestClient customerClient;

    public EbankService(BankAccountRepository accountRepository, CustomerRestClient customerClient) {
        this.accountRepository = accountRepository;
        this.customerClient = customerClient;
    }

    @Transactional(readOnly = true)
    public List<BankAccount> getAllBankAccounts() {
        return accountRepository.findAll().stream().map(this::enrich).toList();
    }

    @Transactional(readOnly = true)
    public BankAccount getBankAccountById(String id) {
        return accountRepository.findById(id).map(this::enrich).orElseThrow(() -> new AccountNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<BankAccount> getAccountsByCustomer(Long customerId) {
        requireCustomer(customerId);
        return accountRepository.findByCustomerId(customerId).stream().map(this::enrich).toList();
    }

    public BankAccount save(AccountRequest request) {
        requireCustomer(request.customerId());
        BankAccount account = new BankAccount(request.balance(), request.type().trim().toUpperCase(), request.customerId());
        account.setId(UUID.randomUUID().toString());
        account.setCreatedAt(Instant.now());
        return enrich(accountRepository.save(account));
    }

    public BankAccount update(String id, AccountRequest request) {
        requireCustomer(request.customerId());
        BankAccount account = accountRepository.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
        account.setBalance(request.balance());
        account.setType(request.type().trim().toUpperCase());
        account.setCustomerId(request.customerId());
        return enrich(accountRepository.save(account));
    }

    public void delete(String id) {
        BankAccount account = accountRepository.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
        accountRepository.delete(account);
    }

    private void requireCustomer(Long customerId) {
        Customer customer = customerClient.getCustomerById(customerId);
        if (customer == null) throw new CustomerNotFoundException(customerId);
    }

    private BankAccount enrich(BankAccount account) {
        Customer customer = customerClient.getCustomerById(account.getCustomerId());
        account.setCustomer(customer);
        return account;
    }
}
