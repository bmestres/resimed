package cat.itacademy.s05.appointmentsapp.identity.application.port.in;

public interface LoginUseCase {
    LoginResult login(LoginCommand loginCommand);
}
