package cat.itacademy.s05.appointmentsapp.staff.adapter.out.persistence;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.identity.domain.UserAccountId;
import cat.itacademy.s05.appointmentsapp.staff.domain.Staff;
import cat.itacademy.s05.appointmentsapp.staff.domain.StaffId;

public class StaffMapper {

    private StaffMapper() {}

    static Staff toDomain(StaffJpaEntity staffEntity) {

        return Staff.recreate(new StaffId(staffEntity.getId()),
                new CareHomeId(staffEntity.getCareHomeId()),
                new UserAccountId(staffEntity.getUserAccountId()),
                staffEntity.getCreatedAt());
    }

    static StaffJpaEntity toEntity(Staff staffDomain) {

        return new StaffJpaEntity(staffDomain.getId().value(),
                staffDomain.getCareHomeId().value(),
                staffDomain.getUserAccountId().value(),
                staffDomain.getCreatedAt());
    }
}
