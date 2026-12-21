package cat.itacademy.s05.appointmentsapp.carehome.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CareHomeTest {

    private static final CareHomeId VALID_ID = new CareHomeId(UUID.randomUUID());
    private static final Instant VALID_CREATED_AT = Instant.parse("1970-01-01T00:00:00Z");

    @Test
    void createWithValidParametersReturnsAnActiveCareHome() {

        String validName = "Valid Name";
        var currentCareHome = CareHome.create(VALID_ID, validName, VALID_CREATED_AT);

        assertEquals(VALID_ID, currentCareHome.getId());
        assertEquals(validName, currentCareHome.getName());
        assertTrue(currentCareHome.isActive() );
        assertEquals(VALID_CREATED_AT, currentCareHome.getCreatedAt());
    }

    @Test
    void createWithInvalidNameShouldThrowException() {

        assertThrows(IllegalArgumentException.class, ()-> CareHome.create(VALID_ID, "  ", VALID_CREATED_AT));
    }

    @Test
    void recreateWithValidParametersReturnsAnActiveCareHome() {

        String validName = "Valid Name";
        var currentCareHome = CareHome.recreate(VALID_ID, validName, true, VALID_CREATED_AT);

        assertEquals(VALID_ID, currentCareHome.getId());
        assertEquals(validName, currentCareHome.getName());
        assertTrue(currentCareHome.isActive() );
        assertEquals(VALID_CREATED_AT, currentCareHome.getCreatedAt());
    }

    @Test
    void recreateWithValidParametersReturnsAnInactiveCareHome() {

        String validName = "Valid Name";
        var currentCareHome = CareHome.recreate(VALID_ID, validName, false, VALID_CREATED_AT);

        assertEquals(VALID_ID, currentCareHome.getId());
        assertEquals(validName, currentCareHome.getName());
        assertFalse(currentCareHome.isActive() );
        assertEquals(VALID_CREATED_AT, currentCareHome.getCreatedAt());
    }


}