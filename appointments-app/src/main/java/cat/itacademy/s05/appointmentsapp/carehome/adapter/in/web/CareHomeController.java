package cat.itacademy.s05.appointmentsapp.carehome.adapter.in.web;

import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeCommand;
import cat.itacademy.s05.appointmentsapp.carehome.application.port.in.RegisterCareHomeUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/care-homes")
public class CareHomeController {

    private final RegisterCareHomeUseCase registerCareHomeUseCase;

    public CareHomeController(RegisterCareHomeUseCase registerCareHomeUseCase) {
        this.registerCareHomeUseCase = registerCareHomeUseCase;
    }

    @PostMapping
    CareHomeResponseDto register(@Valid @RequestBody CareHomeRequestDto request) {
        var careHomeId = registerCareHomeUseCase.register(
                new RegisterCareHomeCommand(request.name())
        );
        return new CareHomeResponseDto(careHomeId.value());
    }
}
