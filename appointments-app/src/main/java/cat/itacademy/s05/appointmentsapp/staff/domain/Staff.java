package cat.itacademy.s05.appointmentsapp.staff.domain;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;

import java.time.Instant;
import java.util.Objects;

public class Staff {

    private final StaffId id;
    private final CareHomeId careHomeId;
    private final UserAccountId userAccountId;
    private final Instant createdAt;

    private Staff(StaffId id, CareHomeId careHomeId, UserAccountId userAccountId, Instant createdAt) {

        checkInputData(id, careHomeId, userAccountId, createdAt);

        this.id = id;
        this.careHomeId = careHomeId;
        this.userAccountId = userAccountId;
        this.createdAt = createdAt;
    }

    public StaffId getId() {
        return id;
    }

    public CareHomeId getCareHomeId() {
        return careHomeId;
    }

    public UserAccountId getUserAccountId() {
        return userAccountId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static Staff create(StaffId id,
                               CareHomeId careHomeId,
                               UserAccountId userAccountId,
                               Instant createdAt) {

        return new Staff(id, careHomeId, userAccountId, createdAt);
    }

    public static Staff recreate(StaffId id,
                                 CareHomeId careHomeId,
                                 UserAccountId userAccountId,
                                 Instant createdAt) {

        return new Staff(id, careHomeId, userAccountId, createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Staff staff = (Staff) o;
        return Objects.equals(id, staff.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    private static void checkInputData(StaffId id, CareHomeId careHomeId, UserAccountId userAccountId, Instant createdAt) {
        if(id == null) {
            throw new IllegalArgumentException("Staff ID must not be NULL");
        }

        if(careHomeId == null) {
            throw new IllegalArgumentException("Care home ID must not be NULL");
        }

        if(userAccountId == null) {
            throw new IllegalArgumentException("User account ID must not be NULL");
        }

        if(createdAt == null) {
            throw new IllegalArgumentException("Created at value must not be NULL");
        }
    }


}
