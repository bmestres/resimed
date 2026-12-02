package cat.itacademy.s05.appointmentsapp.identity.application.port.in;

import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginCommandTest {

    @Test
    void nullEmailShouldThrowException() {
        assertThrows(IllegalArgumentException.class, ()-> new LoginCommand(null, "ValidPassword"));
    }

    @Test
    void nullPasswordShouldThrowException() {
        Email validEmail = new Email("test@validemail.org");
        assertThrows(IllegalArgumentException.class, ()-> new LoginCommand(validEmail, null));
    }

    @Test
    void emptyPasswordShouldThrowException() {
        Email validEmail = new Email("test@validemail.org");
        assertThrows(IllegalArgumentException.class, ()-> new LoginCommand(validEmail, "  "));
    }

    @Test
    void tooLongPasswordShouldThrowException() {
        Email validEmail = new Email("test@validemail.org");
        String tooLongPassword = "ñ".repeat(73);
        assertThrows(IllegalArgumentException.class, ()-> new LoginCommand(validEmail, tooLongPassword));
    }

    @Test
    void validEmailAndPasswordInitializesProperly() {
        Email validEmail = new Email("test@validemail.org");
        String validPassword = "a".repeat(72);
        assertDoesNotThrow(()-> new LoginCommand(validEmail, validPassword));
    }
}