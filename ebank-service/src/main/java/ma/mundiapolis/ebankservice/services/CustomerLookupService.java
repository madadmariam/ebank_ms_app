package ma.mundiapolis.ebankservice.services;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import feign.FeignException;
import ma.mundiapolis.ebankservice.feign.CustomerRestClient;
import ma.mundiapolis.ebankservice.model.Customer;
import org.springframework.stereotype.Service;

@Service
public class CustomerLookupService {
    private final CustomerRestClient customerClient;

    public CustomerLookupService(CustomerRestClient customerClient) { this.customerClient = customerClient; }

    @CircuitBreaker(name = "customer-service", fallbackMethod = "customerFallback")
    public Customer findById(Long id) { return customerClient.getCustomerById(id); }

    private Customer customerFallback(Long id, Throwable cause) {
        if (cause instanceof FeignException.NotFound) return null;
        throw new CustomerServiceUnavailableException();
    }
}
