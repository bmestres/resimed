package cat.itacademy.s05.appointmentsapp.resident.domain;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;

import java.time.Instant;
import java.util.Objects;

public class Resident {

    private static final int MAX_NAME_LENGTH = 100;

    private static final int MAX_REFERENCE_LENGTH = 20;

    private final ResidentId id;

    private final String name;

    private final CareHomeId careHomeId;

    private final String reference;

    private final Instant createdAt;

    private Resident(ResidentId id, String name, CareHomeId careHomeId, String reference, Instant createdAt) {

        checkInputData(id, name, careHomeId, reference, createdAt);

        this.id = id;
        this.name = name;
        this.careHomeId = careHomeId;
        this.reference = reference;
        this.createdAt = createdAt;
    }

    public ResidentId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CareHomeId getCareHomeId() {
        return careHomeId;
    }

    public String getReference() {
        return reference;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static Resident create(ResidentId id,
                                  String name,
                                  CareHomeId careHomeId,
                                  String reference,
                                  Instant createdAt) {
        return new Resident(id, name, careHomeId, reference, createdAt);
    }

    public static Resident recreate(ResidentId id,
                                    String name,
                                    CareHomeId careHomeId,
                                    String reference,
                                    Instant createdAt) {

        return new Resident(id, name, careHomeId, reference, createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Resident resident = (Resident) o;
        return Objects.equals(id, resident.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    private static void checkInputData(ResidentId id,
                                       String name,
                                       CareHomeId careHomeId,
                                       String reference,
                                       Instant createdAt) {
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
            throw new IllegalArgumentException(String.format("Name length must not be greater than %d", MAX_NAME_LENGTH));
        }

        if(careHomeId == null) {
            throw new IllegalArgumentException("Care home ID must not be NULL");
        }

        if(reference == null) {
            throw new IllegalArgumentException("Reference must not be NULL");
        }

        if(reference.isBlank()) {
            throw new IllegalArgumentException("Reference must not be empty");
        }

        if(reference.length() > MAX_REFERENCE_LENGTH) {
            throw new IllegalArgumentException(String.format("Reference length must not be greater than %d", MAX_REFERENCE_LENGTH));
        }

        if(createdAt == null) {
            throw new IllegalArgumentException("Created at must not be NULL");
        }
    }

}
