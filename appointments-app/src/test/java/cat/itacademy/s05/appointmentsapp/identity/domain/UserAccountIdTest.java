package cat.itacademy.s05.appointmentsapp.identity.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserAccountIdTest {

    @Test
    void constructWithNullValueThrowsException() {

        assertThrows(IllegalArgumentException.class, ()-> new UserAccountId(null));
    }
}