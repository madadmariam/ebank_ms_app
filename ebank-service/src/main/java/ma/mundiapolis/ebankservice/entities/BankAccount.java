package ma.mundiapolis.ebankservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.mundiapolis.ebankservice.model.Customer;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bank_accounts")
public class BankAccount {
    @Id
    private String id;
    @NotNull @DecimalMin(value = "0.00")
    private BigDecimal balance;
    @NotBlank
    @Column(name = "account_type")
    private String type;
    @NotNull
    private Long customerId;
    private Instant createdAt;
    @Transient
    private Customer customer;

    protected BankAccount() { }

    public BankAccount(BigDecimal balance, String type, Long customerId) {
        this.balance = balance;
        this.type = type;
        this.customerId = customerId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
}
