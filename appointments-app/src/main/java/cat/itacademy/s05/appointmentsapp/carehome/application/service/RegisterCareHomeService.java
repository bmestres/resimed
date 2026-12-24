package cat.itacademy.s05.appointmentsapp.carehome.application.service;

import cat.itacademy.s05.appointmentsapp.carehome.application.CareHomeNameAlreadyExistsException;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeCommand;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeUseCase;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.out.CareHomeRepository;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHome;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
public class RegisterCareHomeService implements RegisterCareHomeUseCase {

    private final CareHomeRepository repository;
    private final IdGeneratorPort idGenerator;
    private final Clock clock;

    public RegisterCareHomeService(CareHomeRepository careHomeRepository, IdGeneratorPort idGeneratorPort, Clock clock) {

        this.repository = careHomeRepository;
        this.idGenerator = idGeneratorPort;
        this.clock = clock;
    }

    @Override
    public CareHomeId register(RegisterCareHomeCommand command) {

        if(this.repository.existsByName(command.name())) {
            throw new CareHomeNameAlreadyExistsException();
        }

        var id = new CareHomeId(this.idGenerator.generate());

        var careHome = CareHome.create(id, command.name(), Instant.now(clock));

        repository.save(careHome);

        return id;
    }
}
