package pl.uczelnia.bankkrwi.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pl.uczelnia.bankkrwi.repository.UzytkownikRepository;

@Service
public class LogowanieService implements UserDetailsService {

    private final UzytkownikRepository uzytkownikRepository;

    public LogowanieService(UzytkownikRepository uzytkownikRepository) {
        this.uzytkownikRepository = uzytkownikRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return uzytkownikRepository.findByEmail(email)
            .map(uzytkownik -> User.withUsername(uzytkownik.getEmail())
                .password(uzytkownik.getHaslo())
                .authorities(uzytkownik.getRola().name())
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("Nie znaleziono użytkownika: " + email));
    }
}
