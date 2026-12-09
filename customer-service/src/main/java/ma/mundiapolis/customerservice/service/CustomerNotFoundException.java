package ma.mundiapolis.customerservice.service;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(Long id) { super("Customer " + id + " was not found"); }
}
