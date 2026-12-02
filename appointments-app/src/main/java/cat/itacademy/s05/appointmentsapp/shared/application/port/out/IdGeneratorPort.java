package cat.itacademy.s05.appointmentsapp.shared.application.port.out;

import java.util.UUID;

@FunctionalInterface
public interface IdGeneratorPort {
    UUID generate();
}
