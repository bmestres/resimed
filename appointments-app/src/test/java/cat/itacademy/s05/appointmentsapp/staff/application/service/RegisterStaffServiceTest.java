package cat.itacademy.s05.appointmentsapp.staff.application.service;

import cat.itacademy.s05.appointmentsapp.carehome.application.port.out.CareHomeRepository;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.RegisterUserAccountUseCase;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import cat.itacademy.s05.appointmentsapp.shared.domain.Role;
import cat.itacademy.s05.appointmentsapp.staff.application.CareHomeNotFoundException;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffCommand;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffUseCase;
import cat.itacademy.s05.appointmentsapp.staff.application.port.out.StaffRepository;
import cat.itacademy.s05.appointmentsapp.staff.domain.StaffId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterStaffServiceTest {

    private RegisterStaffUseCase service;

    @Mock
    private StaffRepository repositoryMock;

    @Mock
    private CareHomeRepository careHomeRepositoryMock;

    @Mock
    private RegisterUserAccountUseCase registerUseCaseMock;

    @Mock
    private IdGeneratorPort idGeneratorMock;

    private static final CareHomeId VALID_CARE_HOME_ID = new CareHomeId(UUID.randomUUID());

    private static final Email VALID_EMAIL = new Email("valid@email.com");

    private static final RegisterStaffCommand REGISTER_STAFF_COMMAND = new RegisterStaffCommand(VALID_CARE_HOME_ID, VALID_EMAIL);

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

    private static final UserAccountId VALID_USER_ACCOUNT_ID = new UserAccountId(UUID.randomUUID());

    private static final UUID VALID_UUID = UUID.randomUUID();

    @BeforeEach
    void setup() {
        this.service = new RegisterStaffService(repositoryMock, careHomeRepositoryMock, registerUseCaseMock, FIXED_CLOCK, idGeneratorMock);
    }

    @Test
    void registerWithNonExistingCareHomeShouldReturnExpectedException() {

        when(this.careHomeRepositoryMock.existsById(REGISTER_STAFF_COMMAND.careHomeId()))
                .thenReturn(false);

        assertThrows(CareHomeNotFoundException.class, () -> service.register(REGISTER_STAFF_COMMAND));

        verify(registerUseCaseMock, never()).register(any(), any());
        verify(repositoryMock, never()).save(any());
    }

    @Test
    void registerWithValidPreconditionsShouldSaveStaffInstanceAndReturnExpectedId() {

        when(this.careHomeRepositoryMock.existsById(REGISTER_STAFF_COMMAND.careHomeId()))
                .thenReturn(true);

        when(registerUseCaseMock.register(REGISTER_STAFF_COMMAND.email(), Role.STAFF))
                .thenReturn(VALID_USER_ACCOUNT_ID);

        when(idGeneratorMock.generate())
                .thenReturn(VALID_UUID);

        var currentStaffId = service.register(REGISTER_STAFF_COMMAND);

        assertEquals(new StaffId(VALID_UUID), currentStaffId);

        verify(repositoryMock).save(any());
    }
}