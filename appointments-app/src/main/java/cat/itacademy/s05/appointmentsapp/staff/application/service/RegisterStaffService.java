package cat.itacademy.s05.appointmentsapp.staff.application.service;

import cat.itacademy.s05.appointmentsapp.carehome.application.port.out.CareHomeRepository;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.RegisterUserAccountUseCase;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import cat.itacademy.s05.appointmentsapp.staff.application.CareHomeNotFoundException;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffCommand;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffUseCase;
import cat.itacademy.s05.appointmentsapp.staff.application.port.out.StaffRepository;
import cat.itacademy.s05.appointmentsapp.staff.domain.Staff;
import cat.itacademy.s05.appointmentsapp.staff.domain.StaffId;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class RegisterStaffService implements RegisterStaffUseCase {

    private final StaffRepository repository;
    private final CareHomeRepository careHomeRepository;
    private final RegisterUserAccountUseCase registerUserAccountUseCase;
    private final Clock clock;
    private final IdGeneratorPort idGenerator;

    public RegisterStaffService(StaffRepository repository,
                                CareHomeRepository careHomeRepository,
                                RegisterUserAccountUseCase registerUserAccountUseCase,
                                Clock clock,
                                IdGeneratorPort idGenerator) {
        this.repository = repository;
        this.careHomeRepository = careHomeRepository;
        this.registerUserAccountUseCase = registerUserAccountUseCase;
        this.clock = clock;
        this.idGenerator = idGenerator;
    }

    @Override
    @Transactional
    public StaffId register(RegisterStaffCommand registerStaffCommand) {

        if(!this.careHomeRepository.existsById(registerStaffCommand.careHomeId())) {
            throw new CareHomeNotFoundException();
        }

        var userAccountId = this.registerUserAccountUseCase.register(registerStaffCommand.email(), Role.STAFF);

        var staffId = new StaffId(idGenerator.generate());

        this.repository.save(Staff.create(
                staffId,
                registerStaffCommand.careHomeId(),
                userAccountId,
                Instant.now(this.clock))
        );

        return staffId;
    }
}
