package cat.itacademy.s05.appointmentsapp.shared.adapter.out.id;

import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RandomUuidGenerator implements IdGeneratorPort {
    @Override
    public UUID generate() {
        return UUID.randomUUID();
    }
}
