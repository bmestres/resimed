package cat.itacademy.s05.appointmentsapp.carehome.domain;

import java.time.Instant;
import java.util.Objects;

public class CareHome {

    private static final int MAX_NAME_LENGTH = 100;
    private final CareHomeId id;
    private final String name;
    private final boolean active;
    private final Instant createdAt;

    private CareHome(CareHomeId id, String name, boolean active, Instant createdAt) {

        checkInputData(id, name, createdAt);

        this.id = id;
        this.name = name;
        this.active = active;
        this.createdAt = createdAt;
    }

    public CareHomeId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static CareHome create(CareHomeId id, String name, Instant createdAt) {
        return new CareHome(id, name, true, createdAt);
    }

    public static CareHome recreate(CareHomeId id, String name, boolean active, Instant createdAt) {
        return new CareHome(id, name, active, createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CareHome careHome = (CareHome) o;
        return Objects.equals(id, careHome.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    private static void checkInputData(CareHomeId id, String name, Instant createdAt) {
        if(id == null) {
            throw new IllegalArgumentException("ID must not be NULL");
        }
        if(name == null) {
            throw new IllegalArgumentException("Name must not be NULL");
        }
        if(name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }

        if(name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Name must not excede 100 characters");
        }

        if(createdAt == null) {
            throw new IllegalArgumentException("Created at must not be NULL");
        }
    }
}
