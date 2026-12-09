package ma.mundiapolis.ebankservice.services;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(Long id) { super("Customer " + id + " was not found"); }
}
