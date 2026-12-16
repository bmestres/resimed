package cat.itacademy.s05.appointmentsapp.identity.adapter.in.web.security;

import cat.itacademy.s05.appointmentsapp.identity.application.port.out.UserAccountRepository;
import cat.itacademy.s05.appointmentsapp.identity.domain.Email;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class UserAccountDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public UserAccountDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Email email;

        try {
            email = new Email(username);
        } catch (IllegalArgumentException e) {
            throw new UsernameNotFoundException("Incorrect credentials");
        }

        var allegedUserAccount = userAccountRepository.findByEmail(email);

        if(allegedUserAccount.isEmpty() || !allegedUserAccount.get().canLogIn()) {
            throw new UsernameNotFoundException("Incorrect credentials");
        }

        var userAccount = allegedUserAccount.get();

        return User.withUsername(userAccount.getId().value().toString())
                .password(userAccount.getPasswordHash().orElseThrow().value())
                .roles(userAccount.getRole().name())
                .build();
    }
}
