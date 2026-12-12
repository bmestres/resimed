package cat.itacademy.s05.appointmentsapp;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

public class ArchitectureDocumentationTest {

    @Test
    void writeDocumentation() {
        ApplicationModules modules = ApplicationModules.of(AppointmentsAppApplication.class);
        new Documenter(modules).writeDocumentation();
    }
}
