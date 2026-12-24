package cat.itacademy.s05.appointmentsapp.staff.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.staff.application.port.out.StaffRepository;
import cat.itacademy.s05.appointmentsapp.staff.domain.Staff;
import org.springframework.stereotype.Repository;

@Repository
public class StaffPersistenceAdapter implements StaffRepository {

    private final StaffDao staffDao;

    public StaffPersistenceAdapter(StaffDao staffDao) {
        this.staffDao = staffDao;
    }

    @Override
    public void save(Staff staff) {
        this.staffDao.save(StaffMapper.toEntity(staff));
    }
}
