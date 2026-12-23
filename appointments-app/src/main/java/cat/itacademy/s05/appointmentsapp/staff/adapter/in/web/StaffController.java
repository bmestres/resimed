package cat.itacademy.s05.appointmentsapp.staff.adapter.in.web;

import cat.itacademy.s05.appointmentsapp.carehome.domain.CareHomeId;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffCommand;
import cat.itacademy.s05.appointmentsapp.staff.application.port.in.RegisterStaffUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class StaffController {

    private final RegisterStaffUseCase registerStaffService;

    public StaffController(RegisterStaffUseCase registerStaffService) {

        this.registerStaffService = registerStaffService;
    }

    @PostMapping("/care-homes/{careHomeId}/staff")
    StaffResponseDto register(@PathVariable UUID careHomeId,
                              @Valid @RequestBody StaffRequestDto requestDto) {
        var staffId = registerStaffService.register(new RegisterStaffCommand(new CareHomeId(careHomeId), new Email(requestDto.email())));

        return new StaffResponseDto(staffId.value());
    }
}
