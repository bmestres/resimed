package cat.itacademy.s05.appointmentsapp.staff.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "staff")
public class StaffJpaEntity {

    @Id
    private UUID id;

    @Column(name = "care_home_id")
    private UUID careHomeId;

    @Column(name = "user_account_id")
    private UUID userAccountId;

    @Column(name = "created_at")
    private Instant createdAt;

    protected StaffJpaEntity() {
    }

    public StaffJpaEntity(UUID id, UUID careHomeId, UUID userAccountId, Instant createdAt) {
        this.id = id;
        this.careHomeId = careHomeId;
        this.userAccountId = userAccountId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCareHomeId() {
        return careHomeId;
    }

    public UUID getUserAccountId() {
        return userAccountId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
