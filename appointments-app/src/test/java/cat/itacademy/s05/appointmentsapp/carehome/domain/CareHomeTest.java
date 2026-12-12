package cat.itacademy.s05.appointmentsapp.carehome.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CareHomeTest {

    private final CareHomeId validId = new CareHomeId(UUID.randomUUID());
    private final Instant validCreatedAt = Instant.parse("1970-01-01T00:00:00Z");

    @Test
    void registerWithValidParametersReturnsAnActiveCareHome() {

        String validName = "Valid Name";
        var currentCareHome = CareHome.register(validId, validName, validCreatedAt);

        assertEquals(validId, currentCareHome.getId());
        assertEquals(validName, currentCareHome.getName());
        assertTrue(currentCareHome.isActive() );
        assertEquals(validCreatedAt, currentCareHome.getCreatedAt());
    }

    @Test
    void registerWithInvalidNameShouldThrowException() {

        assertThrows(IllegalArgumentException.class, ()-> CareHome.register(validId, "  ", validCreatedAt));

    }

}