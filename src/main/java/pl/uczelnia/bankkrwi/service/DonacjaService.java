package pl.uczelnia.bankkrwi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.uczelnia.bankkrwi.model.Donacja;
import pl.uczelnia.bankkrwi.model.JednostkaKrwi;
import pl.uczelnia.bankkrwi.model.Uzytkownik;
import pl.uczelnia.bankkrwi.model.enums.StatusJednostki;
import pl.uczelnia.bankkrwi.repository.DonacjaRepository;
import pl.uczelnia.bankkrwi.repository.JednostkaKrwiRepository;
import pl.uczelnia.bankkrwi.repository.UzytkownikRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class DonacjaService {

    private static final int DNI_PRZERWY = 56;

    private final DonacjaRepository donacjaRepository;
    private final JednostkaKrwiRepository jednostkaKrwiRepository;
    private final UzytkownikRepository uzytkownikRepository;

    public DonacjaService(DonacjaRepository donacjaRepository,
                          JednostkaKrwiRepository jednostkaKrwiRepository,
                          UzytkownikRepository uzytkownikRepository) {
        this.donacjaRepository = donacjaRepository;
        this.jednostkaKrwiRepository = jednostkaKrwiRepository;
        this.uzytkownikRepository = uzytkownikRepository;
    }

    public List<Donacja> wszystkieDonacje() {
        return donacjaRepository.findAllByOrderByDataDonacjiDesc();
    }

    @Transactional
    public void zarejestruj(Long dawcaId, String emailPracownika, int objetoscMl,
                            String placowka, boolean badanieZaliczone) {
        Uzytkownik dawca = uzytkownikRepository.findById(dawcaId)
            .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono dawcy o ID: " + dawcaId));

        LocalDate dzis = LocalDate.now();
        LocalDate ostatniaDonacja = dawca.getDataOstatniejDonacji();
        if (ostatniaDonacja != null && ostatniaDonacja.plusDays(DNI_PRZERWY).isAfter(dzis)) {
            throw new IllegalStateException("Dawca nie przeszedł wymaganej 56-dniowej karencji.");
        }

        Uzytkownik pracownik = uzytkownikRepository.findByEmail(emailPracownika).orElse(null);

        Donacja donacja = donacjaRepository.save(
            new Donacja(dawca, pracownik, dzis, objetoscMl, placowka, badanieZaliczone)
        );

        dawca.setDataOstatniejDonacji(dzis);
        uzytkownikRepository.save(dawca);

        if (badanieZaliczone) {
            String kodWoreczka = "PL-" + dzis.getYear() + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            jednostkaKrwiRepository.save(new JednostkaKrwi(kodWoreczka, donacja, StatusJednostki.DOSTEPNA));
        }
    }
}
