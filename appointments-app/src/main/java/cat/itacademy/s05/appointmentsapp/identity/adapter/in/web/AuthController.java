package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web;

import cat.itacademy.s05.appointmentsapp.identity.application.port.in.LoginCommand;
import cat.itacademy.s05.appointmentsapp.identity.application.port.in.LoginUseCase;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final LoginUseCase loginUseCase;

    public AuthController(LoginUseCase loginUseCase) {
        this.loginUseCase = loginUseCase;
    }

    @PostMapping("/login")
    LoginResponse login(@Valid @RequestBody LoginRequest request) {
        LoginCommand loginCommand = new LoginCommand(new Email(request.email()), request.password());
        var loginResult = loginUseCase.login(loginCommand);
        return new LoginResponse(loginResult.accessToken(), loginResult.expiresAt());
    }
}
