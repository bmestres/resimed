package cat.itacademy.s05.appointmentsapp.resident.domain;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ResidentTest {

    private static final ResidentId VALID_RESIDENT_ID = new ResidentId(UUID.randomUUID());
    private static final CareHomeId VALID_CARE_HOME_ID = new CareHomeId(UUID.randomUUID());
    private static final String VALID_NAME = "Valid Name";
    private static final String VALID_REFERENCE = "Valid reference";
    private static final Instant VALID_CREATED_AT = Instant.parse("1970-01-01T00:00:00Z");

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_REFERENCE_LENGTH = 20;

    @Test
    void createWithValidArgumentsReturnsReturnsExpectedResident() {

        var resident = Resident.create(VALID_RESIDENT_ID, VALID_NAME, VALID_CARE_HOME_ID, VALID_REFERENCE, VALID_CREATED_AT);

        assertEquals(VALID_RESIDENT_ID, resident.getId());
        assertEquals(VALID_NAME, resident.getName());
        assertEquals(VALID_CARE_HOME_ID, resident.getCareHomeId());
        assertEquals(VALID_REFERENCE, resident.getReference());
        assertEquals(VALID_CREATED_AT, resident.getCreatedAt());
    }

    @Test
    void createWithEmptyNameShouldThrowExpectedException() {

        assertThrows(IllegalArgumentException.class, () -> Resident.create(VALID_RESIDENT_ID, "   ", VALID_CARE_HOME_ID, VALID_REFERENCE, VALID_CREATED_AT));
    }

    @Test
    void createWithTooLongNameShouldThrowExpectedException() {

        assertThrows(IllegalArgumentException.class, () -> Resident.create(VALID_RESIDENT_ID, "a".repeat(MAX_NAME_LENGTH + 1), VALID_CARE_HOME_ID, VALID_REFERENCE, VALID_CREATED_AT));
    }

    @Test
    void createWithEmptyReferenceShouldThrowExpectedException() {

        assertThrows(IllegalArgumentException.class, () -> Resident.create(VALID_RESIDENT_ID, VALID_NAME, VALID_CARE_HOME_ID, "   ", VALID_CREATED_AT));
    }

    @Test
    void createWithTooLongReferenceShouldThrowExpectedException() {

        assertThrows(IllegalArgumentException.class, () -> Resident.create(VALID_RESIDENT_ID, VALID_NAME, VALID_CARE_HOME_ID, "a".repeat(MAX_REFERENCE_LENGTH + 1), VALID_CREATED_AT));
    }

    @ParameterizedTest
    @MethodSource("argumentsWithOneNull")
    void createWithOneNullShouldThrowExpectedException(String nullField,
                                                       ResidentId residentId,
                                                       String name,
                                                       CareHomeId careHomeId,
                                                       String reference,
                                                       Instant createdAt) {

        assertThrows(IllegalArgumentException.class, ()-> Resident.create(residentId, name, careHomeId, reference, createdAt));
    }


    @Test
    void recreateWithValidArgumentsReturnsReturnsExpectedResident() {

        var resident = Resident.recreate(VALID_RESIDENT_ID, VALID_NAME, VALID_CARE_HOME_ID, VALID_REFERENCE, VALID_CREATED_AT);

        assertEquals(VALID_RESIDENT_ID, resident.getId());
        assertEquals(VALID_NAME, resident.getName());
        assertEquals(VALID_CARE_HOME_ID, resident.getCareHomeId());
        assertEquals(VALID_REFERENCE, resident.getReference());
        assertEquals(VALID_CREATED_AT, resident.getCreatedAt());
    }

    @Test
    void recreateWithEmptyNameShouldThrowExpectedException() {

        assertThrows(IllegalArgumentException.class, () -> Resident.recreate(VALID_RESIDENT_ID, "   ", VALID_CARE_HOME_ID, VALID_REFERENCE, VALID_CREATED_AT));
    }

    @Test
    void recreateWithTooLongNameShouldThrowExpectedException() {

        assertThrows(IllegalArgumentException.class, () -> Resident.recreate(VALID_RESIDENT_ID, "a".repeat(MAX_NAME_LENGTH + 1), VALID_CARE_HOME_ID, VALID_REFERENCE, VALID_CREATED_AT));
    }

    @Test
    void recreateWithEmptyReferenceShouldThrowExpectedException() {

        assertThrows(IllegalArgumentException.class, () -> Resident.recreate(VALID_RESIDENT_ID, VALID_NAME, VALID_CARE_HOME_ID, "   ", VALID_CREATED_AT));
    }

    @Test
    void recreateWithTooLongReferenceShouldThrowExpectedException() {

        assertThrows(IllegalArgumentException.class, () -> Resident.recreate(VALID_RESIDENT_ID, VALID_NAME, VALID_CARE_HOME_ID, "a".repeat(MAX_REFERENCE_LENGTH + 1), VALID_CREATED_AT));
    }

    @ParameterizedTest
    @MethodSource("argumentsWithOneNull")
    void recreateWithOneNullShouldThrowExpectedException(String nullField,
                                                       ResidentId residentId,
                                                       String name,
                                                       CareHomeId careHomeId,
                                                       String reference,
                                                       Instant createdAt) {

        assertThrows(IllegalArgumentException.class, ()-> Resident.recreate(residentId, name, careHomeId, reference, createdAt));
    }

    private static Stream<Arguments> argumentsWithOneNull() {
        return Stream.of(
                Arguments.of("residentId", null, VALID_NAME, VALID_CARE_HOME_ID, VALID_REFERENCE, VALID_CREATED_AT),
                Arguments.of("name", VALID_RESIDENT_ID, null, VALID_CARE_HOME_ID, VALID_REFERENCE, VALID_CREATED_AT),
                Arguments.of("careHomeId", VALID_RESIDENT_ID, VALID_NAME, null, VALID_REFERENCE, VALID_CREATED_AT),
                Arguments.of("reference", VALID_RESIDENT_ID, VALID_NAME, VALID_CARE_HOME_ID, null, VALID_CREATED_AT),
                Arguments.of("createdAt", VALID_RESIDENT_ID, VALID_NAME, VALID_CARE_HOME_ID, VALID_REFERENCE, null)
        );
    }
}