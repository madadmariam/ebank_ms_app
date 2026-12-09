package ma.mundiapolis.customerservice.config;

import ma.mundiapolis.customerservice.entities.Customer;
import ma.mundiapolis.customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CustomerDataInitializer {
    @Bean
    CommandLineRunner seedCustomers(CustomerRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Customer("Yassine Bensaid", "yassine.bensaid@example.test"));
                repository.save(new Customer("Imane Alaoui", "imane.alaoui@example.test"));
                repository.save(new Customer("Sara Amrani", "sara.amrani@example.test"));
            }
        };
    }
}
