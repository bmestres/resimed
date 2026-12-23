package cat.itacademy.s05.appointmentsapp.staff.application;

public class CareHomeNotFoundException extends RuntimeException {
    public CareHomeNotFoundException() {
        super("Care home not found");
    }
}
