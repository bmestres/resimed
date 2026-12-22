package cat.itacademy.s05.appointmentsapp.staff.domain;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class StaffTest {

    private static final StaffId VALID_ID = new StaffId(UUID.randomUUID());
    private static final CareHomeId VALID_CARE_HOME_ID = new CareHomeId(UUID.randomUUID());
    private static final UserAccountId VALID_USER_ACCOUNT_ID = new UserAccountId(UUID.randomUUID());
    private static final Instant VALID_CREATED_AT = Instant.parse("1970-01-01T00:00:00Z");

    @Test
    void createWithValidParametersReturnsANewStaffInstance() {

        var currentStaff = Staff.create(VALID_ID, VALID_CARE_HOME_ID, VALID_USER_ACCOUNT_ID, VALID_CREATED_AT);

        assertEquals(VALID_ID, currentStaff.getId());
        assertEquals(VALID_CARE_HOME_ID, currentStaff.getCareHomeId());
        assertEquals(VALID_USER_ACCOUNT_ID, currentStaff.getUserAccountId());
        assertEquals(VALID_CREATED_AT, currentStaff.getCreatedAt());
    }

    @ParameterizedTest
    @MethodSource("argumentsWithOneNull")
    void createWithNullArgumentsThrowsExpectedException(String nullField,
                                                        StaffId id,
                                                        CareHomeId careHomeId,
                                                        UserAccountId userAccountId,
                                                        Instant createdAt) {

        assertThrows(IllegalArgumentException.class, ()-> Staff.create(id, careHomeId, userAccountId, createdAt));
    }

    @Test
    void recreateWithValidParametersReturnsANewStaffInstance() {

        var currentStaff = Staff.recreate(VALID_ID, VALID_CARE_HOME_ID, VALID_USER_ACCOUNT_ID, VALID_CREATED_AT);

        assertEquals(VALID_ID, currentStaff.getId());
        assertEquals(VALID_CARE_HOME_ID, currentStaff.getCareHomeId());
        assertEquals(VALID_USER_ACCOUNT_ID, currentStaff.getUserAccountId());
        assertEquals(VALID_CREATED_AT, currentStaff.getCreatedAt());
    }

    @Test
    void recreateWithNullParameterThrowsExpectedException() {
        assertThrows(IllegalArgumentException.class, ()-> Staff.recreate(VALID_ID, null, VALID_USER_ACCOUNT_ID, VALID_CREATED_AT));
    }

    private static Stream<Arguments> argumentsWithOneNull() {
        return Stream.of(
                Arguments.of("id", null, VALID_CARE_HOME_ID, VALID_USER_ACCOUNT_ID, VALID_CREATED_AT),
                Arguments.of("careHomeId", VALID_ID, null, VALID_USER_ACCOUNT_ID, VALID_CREATED_AT),
                Arguments.of("userAccountId", VALID_ID, VALID_CARE_HOME_ID, null, VALID_CREATED_AT),
                Arguments.of("createdAt", VALID_ID, VALID_CARE_HOME_ID, VALID_USER_ACCOUNT_ID, null)
        );
    }
}