package cat.itacademy.s05.appointmentsapp.carehome.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CareHomeTest {

    private static final CareHomeId VALID_ID = new CareHomeId(UUID.randomUUID());
    private static final String VALID_NAME = "Valid Name";
    private static final Instant VALID_CREATED_AT = Instant.parse("1970-01-01T00:00:00Z");

    @Test
    void createWithValidParametersReturnsAnActiveCareHome() {

        var currentCareHome = CareHome.create(VALID_ID, VALID_NAME, VALID_CREATED_AT);

        assertEquals(VALID_ID, currentCareHome.getId());
        assertEquals(VALID_NAME, currentCareHome.getName());
        assertTrue(currentCareHome.isActive() );
        assertEquals(VALID_CREATED_AT, currentCareHome.getCreatedAt());
    }

    @Test
    void createWithInvalidNameShouldThrowException() {

        assertThrows(IllegalArgumentException.class, ()-> CareHome.create(VALID_ID, "  ", VALID_CREATED_AT));
    }

    @ParameterizedTest
    @MethodSource("argumentsWithOneNull")
    void createWithValidArgumentsAndOneNullShouldThrowExpectedException(String nullField,
                                                                        CareHomeId careHomeId,
                                                                        String careHomeName,
                                                                        Instant createdAt) {

        assertThrows(IllegalArgumentException.class, ()-> CareHome.create(careHomeId, careHomeName, createdAt));
    }

    @Test
    void recreateWithValidParametersReturnsAnActiveCareHome() {

        var currentCareHome = CareHome.recreate(VALID_ID, VALID_NAME, true, VALID_CREATED_AT);

        assertEquals(VALID_ID, currentCareHome.getId());
        assertEquals(VALID_NAME, currentCareHome.getName());
        assertTrue(currentCareHome.isActive() );
        assertEquals(VALID_CREATED_AT, currentCareHome.getCreatedAt());
    }

    @Test
    void recreateWithValidParametersReturnsAnInactiveCareHome() {


        var currentCareHome = CareHome.recreate(VALID_ID, VALID_NAME, false, VALID_CREATED_AT);

        assertEquals(VALID_ID, currentCareHome.getId());
        assertEquals(VALID_NAME, currentCareHome.getName());
        assertFalse(currentCareHome.isActive() );
        assertEquals(VALID_CREATED_AT, currentCareHome.getCreatedAt());
    }

    private static Stream<Arguments> argumentsWithOneNull() {
        return Stream.of(
                Arguments.of("careHomeId", null, VALID_NAME, VALID_CREATED_AT),
                Arguments.of("careHomeName", VALID_ID, null, VALID_CREATED_AT),
                Arguments.of("createdAt", VALID_ID, VALID_NAME, null)
        );
    }
}