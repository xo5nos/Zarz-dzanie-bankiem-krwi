package pl.uczelnia.bankkrwi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.uczelnia.bankkrwi.model.Uzytkownik;
import pl.uczelnia.bankkrwi.model.enums.Rola;
import java.util.List;
import java.util.Optional;

public interface UzytkownikRepository extends JpaRepository<Uzytkownik, Long> {
    Optional<Uzytkownik> findByEmail(String email);
    List<Uzytkownik> findByRola(Rola rola);
}
