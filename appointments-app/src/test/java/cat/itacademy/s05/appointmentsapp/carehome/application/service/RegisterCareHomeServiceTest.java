package cat.itacademy.s05.appointmentsapp.carehome.application.service;

import cat.itacademy.s05.appointmentsapp.carehome.application.CareHomeNameAlreadyExistsException;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeCommand;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeUseCase;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.out.CareHomeRepository;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHome;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterCareHomeServiceTest {

    @Mock
    private CareHomeRepository careHomePort;

    @Mock
    private IdGeneratorPort idGenerator;

    private RegisterCareHomeUseCase registerCareHomeService;

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

    private RegisterCareHomeCommand command;

    @BeforeEach
    void setup() {

        this.registerCareHomeService = new RegisterCareHomeService(careHomePort, idGenerator, FIXED_CLOCK);

        this.command = new RegisterCareHomeCommand("Valid name");
    }

    @Test
    void registerWithExistingNameShouldThrowExceptionAndNeverSave() {

        when(this.careHomePort.existsByName(command.name())).thenReturn(true);

        assertThrows(CareHomeNameAlreadyExistsException.class, ()-> this.registerCareHomeService.register(command));
        verify(this.careHomePort, never()).save(any());
    }

    @Test
    void registerWithNonExistingNameShouldSaveAndReturnExpectedId() {

        var validId = UUID.randomUUID();

        when(this.careHomePort.existsByName(command.name())).thenReturn(false);
        when(this.idGenerator.generate()).thenReturn(validId);

        var resultId = registerCareHomeService.register(command);

        assertEquals(new CareHomeId(validId), resultId);
        verify(this.careHomePort).save(any(CareHome.class));
    }
}