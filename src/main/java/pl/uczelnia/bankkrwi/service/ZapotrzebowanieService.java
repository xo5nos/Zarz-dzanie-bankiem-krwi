package pl.uczelnia.bankkrwi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.uczelnia.bankkrwi.model.JednostkaKrwi;
import pl.uczelnia.bankkrwi.model.Uzytkownik;
import pl.uczelnia.bankkrwi.model.Zapotrzebowanie;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.Pilnosc;
import pl.uczelnia.bankkrwi.model.enums.StatusJednostki;
import pl.uczelnia.bankkrwi.model.enums.StatusZapotrzebowania;
import pl.uczelnia.bankkrwi.repository.JednostkaKrwiRepository;
import pl.uczelnia.bankkrwi.repository.UzytkownikRepository;
import pl.uczelnia.bankkrwi.repository.ZapotrzebowanieRepository;
import java.time.LocalDate;
import java.util.List;

@Service
public class ZapotrzebowanieService {

    private final ZapotrzebowanieRepository zapotrzebowanieRepository;
    private final JednostkaKrwiRepository jednostkaKrwiRepository;
    private final UzytkownikRepository uzytkownikRepository;

    public ZapotrzebowanieService(ZapotrzebowanieRepository zapotrzebowanieRepository,
                                  JednostkaKrwiRepository jednostkaKrwiRepository,
                                  UzytkownikRepository uzytkownikRepository) {
        this.zapotrzebowanieRepository = zapotrzebowanieRepository;
        this.jednostkaKrwiRepository = jednostkaKrwiRepository;
        this.uzytkownikRepository = uzytkownikRepository;
    }

    public void zloz(String emailSzpitala, GrupaKrwi grupaKrwi, int liczbaJednostek, Pilnosc pilnosc) {
        if (liczbaJednostek < 1) {
            throw new IllegalArgumentException("Liczba jednostek musi być większa od zera.");
        }
        Uzytkownik szpital = uzytkownikRepository.findByEmail(emailSzpitala)
            .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono konta szpitala."));

        zapotrzebowanieRepository.save(new Zapotrzebowanie(szpital, grupaKrwi, liczbaJednostek, pilnosc));
    }

    @Transactional
    public void zrealizuj(Long id) {
        Zapotrzebowanie zapotrzebowanie = znajdzOtwarte(id);

        List<JednostkaKrwi> dostepne = jednostkaKrwiRepository
            .findByGrupaKrwiAndStatusAndDataWaznosciAfterOrderByDataWaznosciAsc(
                zapotrzebowanie.getGrupaKrwi(), StatusJednostki.DOSTEPNA, LocalDate.now()
            );

        if (dostepne.size() < zapotrzebowanie.getLiczbaJednostek()) {
            throw new IllegalStateException(
                "Brak wystarczającej liczby ważnych jednostek w magazynie. Dostępne: " + dostepne.size()
            );
        }

        for (JednostkaKrwi jednostka : dostepne.subList(0, zapotrzebowanie.getLiczbaJednostek())) {
            jednostka.setStatus(StatusJednostki.WYDANA);
            jednostka.setZapotrzebowanie(zapotrzebowanie);
            jednostkaKrwiRepository.save(jednostka);
        }

        zapotrzebowanie.setStatus(StatusZapotrzebowania.ZREALIZOWANE);
        zapotrzebowanieRepository.save(zapotrzebowanie);
    }

    @Transactional
    public void odrzuc(Long id) {
        Zapotrzebowanie zapotrzebowanie = znajdzOtwarte(id);
        zapotrzebowanie.setStatus(StatusZapotrzebowania.ODRZUCONE);
        zapotrzebowanieRepository.save(zapotrzebowanie);
    }

    private Zapotrzebowanie znajdzOtwarte(Long id) {
        Zapotrzebowanie zapotrzebowanie = zapotrzebowanieRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono zapotrzebowania."));
        if (!zapotrzebowanie.isOtwarte()) {
            throw new IllegalStateException("Zapotrzebowanie zostało już zamknięte.");
        }
        return zapotrzebowanie;
    }
}
