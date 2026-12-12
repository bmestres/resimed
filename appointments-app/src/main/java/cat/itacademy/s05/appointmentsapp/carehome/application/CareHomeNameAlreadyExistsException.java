package cat.itacademy.s05.appointmentsapp.carehome.application;

public class CareHomeNameAlreadyExistsException extends RuntimeException {
    public CareHomeNameAlreadyExistsException() {
        super("Care home already exists");
    }
}
