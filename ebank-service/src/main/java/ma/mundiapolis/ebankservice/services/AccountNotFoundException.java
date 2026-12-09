package ma.mundiapolis.ebankservice.services;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String id) { super("Account " + id + " was not found"); }
}
