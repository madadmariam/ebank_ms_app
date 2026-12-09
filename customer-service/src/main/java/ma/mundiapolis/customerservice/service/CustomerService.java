package ma.mundiapolis.customerservice.service;

import ma.mundiapolis.customerservice.entities.Customer;
import ma.mundiapolis.customerservice.entities.CustomerRequest;
import ma.mundiapolis.customerservice.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Customer> findAll() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    public Customer create(CustomerRequest request) {
        String email = normalizeEmail(request.email());
        if (repository.existsByEmailIgnoreCase(email)) throw new DuplicateCustomerEmailException(email);
        return repository.save(new Customer(request.name().trim(), email));
    }

    public Customer update(Long id, CustomerRequest request) {
        Customer customer = findById(id);
        String email = normalizeEmail(request.email());
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) throw new DuplicateCustomerEmailException(email);
        customer.setName(request.name().trim());
        customer.setEmail(email);
        return repository.save(customer);
    }

    public void delete(Long id) { repository.delete(findById(id)); }

    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
