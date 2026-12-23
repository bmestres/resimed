package cat.itacademy.s05.appointmentsapp.staff.application.service;

import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import cat.itacademy.s05.appointmentsapp.staff.application.CareHomeNotFoundException;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffCommand;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffUseCase;
import cat.itacademy.s05.appointmentsapp.staff.application.port.out.CareHomeLookupPort;
import cat.itacademy.s05.appointmentsapp.staff.application.port.out.StaffAccountPort;
import cat.itacademy.s05.appointmentsapp.staff.application.port.out.StaffRepository;
import cat.itacademy.s05.appointmentsapp.staff.domain.Staff;
import cat.itacademy.s05.appointmentsapp.staff.domain.StaffId;

import java.time.Clock;
import java.time.Instant;

public class RegisterStaffService implements RegisterStaffUseCase {

    private final StaffRepository repository;
    private final CareHomeLookupPort careHomeLookup;
    private final StaffAccountPort staffAccount;
    private final Clock clock;
    private final IdGeneratorPort idGenerator;

    public RegisterStaffService(StaffRepository repository,
                                CareHomeLookupPort careHomeLookup,
                                StaffAccountPort staffAccount,
                                Clock clock,
                                IdGeneratorPort idGenerator) {
        this.repository = repository;
        this.careHomeLookup = careHomeLookup;
        this.staffAccount = staffAccount;
        this.clock = clock;
        this.idGenerator = idGenerator;
    }

    @Override
    public StaffId register(RegisterStaffCommand registerStaffCommand) {

        if(!this.careHomeLookup.exists(registerStaffCommand.careHomeId())) {
            throw new CareHomeNotFoundException();
        }

        var userAccountId = this.staffAccount.registerAccount(registerStaffCommand.email());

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
