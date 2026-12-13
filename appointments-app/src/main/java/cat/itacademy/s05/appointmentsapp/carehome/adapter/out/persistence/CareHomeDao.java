package cat.itacademy.s05.appointmentsapp.carehome.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CareHomeDao extends JpaRepository<CareHomeJpaEntity, UUID> {
    boolean existsByName(String name);
}
