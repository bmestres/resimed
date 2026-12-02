package cat.itacademy.s05.appointmentsapp.identity.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHashTest {

    @Test
    void constructorWithNullValueShouldThrowException() {
        assertThrows(IllegalArgumentException.class, ()-> new PasswordHash(null));
    }

    @Test
    void constructorWithEmptyValueShouldThrowException() {
        assertThrows(IllegalArgumentException.class, ()-> new PasswordHash(" "));
    }
}