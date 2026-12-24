package cat.itacademy.s05.appointmentsapp.carehome.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.carehome.application.port.out.CareHomeRepository;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHome;
import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import org.springframework.stereotype.Repository;

@Repository
public class CareHomePersistenceAdapter implements CareHomeRepository {

    private final CareHomeDao dao;

    public CareHomePersistenceAdapter(CareHomeDao dao) {
        this.dao = dao;
    }

    @Override
    public void save(CareHome careHome) {
        this.dao.save(CareHomeMapper.toEntity(careHome));
    }

    @Override
    public boolean existsByName(String name) {
        return this.dao.existsByName(name);
    }

    @Override
    public boolean existsById(CareHomeId id) {
        return this.dao.existsById(id.value());
    }
}
