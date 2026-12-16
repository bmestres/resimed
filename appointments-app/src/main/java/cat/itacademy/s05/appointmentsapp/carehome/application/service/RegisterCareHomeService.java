package cat.itacademy.s05.appointmentsapp.carehome.application.service;

import cat.itacademy.s05.appointmentsapp.carehome.application.CareHomeNameAlreadyExistsException;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeCommand;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeUseCase;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.out.CareHomeRepository;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHome;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;

import java.time.Clock;
import java.time.Instant;

public class RegisterCareHomeService implements RegisterCareHomeUseCase {

    private final CareHomeRepository careHomeRepository;
    private final IdGeneratorPort idGenerator;
    private final Clock clock;

    public RegisterCareHomeService(CareHomeRepository careHomeRepository, IdGeneratorPort idGeneratorPort, Clock clock) {

        this.careHomeRepository = careHomeRepository;
        this.idGenerator = idGeneratorPort;
        this.clock = clock;
    }

    @Override
    public CareHomeId register(RegisterCareHomeCommand command) {

        if(this.careHomeRepository.existsByName(command.name())) {
            throw new CareHomeNameAlreadyExistsException();
        }

        var id = new CareHomeId(this.idGenerator.generate());

        var careHome = CareHome.create(id, command.name(), Instant.now(clock));

        careHomeRepository.save(careHome);

        return id;
    }
}
