package cat.itacademy.s05.appointmentsapp.staff.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StaffDao extends JpaRepository<StaffJpaEntity, UUID> {
}
