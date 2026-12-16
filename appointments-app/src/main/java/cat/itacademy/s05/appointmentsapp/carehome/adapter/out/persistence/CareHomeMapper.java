package cat.itacademy.s05.appointmentsapp.carehome.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHome;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;

public class CareHomeMapper {

    private CareHomeMapper() {}

    static CareHome toDomain(CareHomeJpaEntity entity) {

        return CareHome.recreate(
                new CareHomeId(entity.getId()),
                entity.getName(),
                entity.isActive(),
                entity.getCreatedAt());
    }

    static CareHomeJpaEntity toEntity(CareHome domain) {

        return new CareHomeJpaEntity(
                domain.getId().value(),
                domain.getName(),
                domain.isActive(),
                domain.getCreatedAt()
        );
    }
}
