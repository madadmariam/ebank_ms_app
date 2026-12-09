package ma.mundiapolis.customerservice.mcp;

import ma.mundiapolis.customerservice.entities.Customer;
import ma.mundiapolis.customerservice.repository.CustomerRepository;
import ma.mundiapolis.customerservice.service.CustomerService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerMcpTools {
    private final CustomerService customerService;
    private final CustomerRepository customerRepository;

    public CustomerMcpTools(CustomerService customerService, CustomerRepository customerRepository) {
        this.customerService = customerService;
        this.customerRepository = customerRepository;
    }

    @McpTool(name = "getAllCustomers", description = "List all registered bank customers")
    public List<Customer> getAllCustomers() { return customerService.findAll(); }

    @McpTool(name = "getCustomerById", description = "Find one bank customer by id")
    public Customer getCustomerById(@McpToolParam(description = "Customer numeric id", required = true) Long id) {
        return customerService.findById(id);
    }

    @McpTool(name = "searchCustomersByName", description = "Search bank customers by part of their name")
    public List<Customer> searchCustomersByName(@McpToolParam(description = "Name or part of a name", required = true) String name) {
        return customerRepository.findByNameContainingIgnoreCase(name.trim());
    }
}
