package ma.mundiapolis.ebankservice.mcp;

import ma.mundiapolis.ebankservice.entities.BankAccount;
import ma.mundiapolis.ebankservice.services.EbankService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AccountMcpTools {
    private final EbankService ebankService;

    public AccountMcpTools(EbankService ebankService) { this.ebankService = ebankService; }

    @McpTool(name = "getAllBankAccounts", description = "List all bank accounts with their customer details")
    public List<BankAccount> getAllBankAccounts() { return ebankService.getAllBankAccounts(); }

    @McpTool(name = "getBankAccountById", description = "Find one bank account by its identifier")
    public BankAccount getBankAccountById(@McpToolParam(description = "Account UUID", required = true) String id) {
        return ebankService.getBankAccountById(id);
    }

    @McpTool(name = "getBankAccountsByCustomerId", description = "List bank accounts owned by a customer")
    public List<BankAccount> getBankAccountsByCustomerId(@McpToolParam(description = "Customer numeric id", required = true) Long customerId) {
        return ebankService.getAccountsByCustomer(customerId);
    }
}
