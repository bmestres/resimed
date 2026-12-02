package cat.itacademy.s05.appointmentsapp.shared.adapter.out.id;

import cat.itacademy.s05.appointmentsapp.shared.application.port.out.IdGeneratorPort;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RandomUuidGeneratorTest {

    IdGeneratorPort testGenerator = new RandomUuidGenerator();

    @Test
    void generateShouldReturnNonNull() {

        assertNotNull(testGenerator.generate());
    }

    @Test
    void generateCallsShouldReturnDifferentResults() {
        UUID idTest01 = testGenerator.generate();
        UUID idTest02 = testGenerator.generate();

        assertNotEquals(idTest01, idTest02);
    }
}