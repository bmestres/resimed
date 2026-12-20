package cat.itacademy.s05.appointmentsapp.identity.application;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException() {
        super("Email already exists");
    }
}
