package ma.mundiapolis.ebankservice.services;

public class CustomerServiceUnavailableException extends RuntimeException {
    public CustomerServiceUnavailableException() { super("Customer service is unavailable"); }
}
