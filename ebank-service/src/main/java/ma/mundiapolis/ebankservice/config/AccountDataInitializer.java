package ma.mundiapolis.ebankservice.config;

import ma.mundiapolis.ebankservice.entities.BankAccount;
import ma.mundiapolis.ebankservice.repository.BankAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Configuration
public class AccountDataInitializer {
    @Bean
    CommandLineRunner seedAccounts(BankAccountRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(account("12500.00", "CURRENT", 1L));
                repository.save(account("48300.50", "SAVINGS", 2L));
                repository.save(account("8700.25", "CURRENT", 3L));
            }
        };
    }

    private BankAccount account(String balance, String type, Long customerId) {
        BankAccount account = new BankAccount(new BigDecimal(balance), type, customerId);
        account.setId(UUID.randomUUID().toString());
        account.setCreatedAt(Instant.now());
        return account;
    }
}
