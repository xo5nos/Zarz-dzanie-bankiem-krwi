package pl.uczelnia.bankkrwi.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pl.uczelnia.bankkrwi.model.Donacja;
import pl.uczelnia.bankkrwi.model.JednostkaKrwi;
import pl.uczelnia.bankkrwi.model.Uzytkownik;
import pl.uczelnia.bankkrwi.model.Zapotrzebowanie;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.Pilnosc;
import pl.uczelnia.bankkrwi.model.enums.Plec;
import pl.uczelnia.bankkrwi.model.enums.Rola;
import pl.uczelnia.bankkrwi.model.enums.StatusJednostki;
import pl.uczelnia.bankkrwi.model.enums.StatusZapotrzebowania;
import pl.uczelnia.bankkrwi.repository.DonacjaRepository;
import pl.uczelnia.bankkrwi.repository.JednostkaKrwiRepository;
import pl.uczelnia.bankkrwi.repository.UzytkownikRepository;
import pl.uczelnia.bankkrwi.repository.ZapotrzebowanieRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DaneStartowe implements CommandLineRunner {

    private final UzytkownikRepository uzytkownikRepository;
    private final DonacjaRepository donacjaRepository;
    private final JednostkaKrwiRepository jednostkaKrwiRepository;
    private final ZapotrzebowanieRepository zapotrzebowanieRepository;
    private final PasswordEncoder koderHasel;

    public DaneStartowe(UzytkownikRepository uzytkownikRepository,
                        DonacjaRepository donacjaRepository,
                        JednostkaKrwiRepository jednostkaKrwiRepository,
                        ZapotrzebowanieRepository zapotrzebowanieRepository,
                        PasswordEncoder koderHasel) {
        this.uzytkownikRepository = uzytkownikRepository;
        this.donacjaRepository = donacjaRepository;
        this.jednostkaKrwiRepository = jednostkaKrwiRepository;
        this.zapotrzebowanieRepository = zapotrzebowanieRepository;
        this.koderHasel = koderHasel;
    }

    @Override
    public void run(String... args) {
        if (uzytkownikRepository.count() > 0) {
            return;
        }

        zapiszUzytkownika("admin@bank.pl", "admin123", "Administrator Systemu", Rola.ROLE_ADMIN);
        Uzytkownik pracownik = zapiszUzytkownika("pracownik@bank.pl", "staff123", "Anna Kowalska", Rola.ROLE_PRACOWNIK);
        Uzytkownik katowice = zapiszUzytkownika("szpital@katowice.pl", "szpital123", "Szpital Kliniczny Katowice", Rola.ROLE_SZPITAL);
        Uzytkownik gliwice = zapiszUzytkownika("szpital@gliwice.pl", "szpital123", "Szpital Miejski Gliwice", Rola.ROLE_SZPITAL);

        Uzytkownik jan = zapiszDawce("dawca@mail.pl", "Jan Nowak", GrupaKrwi.ZERO_MINUS, Plec.MEZCZYZNA);
        Uzytkownik maria = zapiszDawce("maria@mail.pl", "Maria Wiśniewska", GrupaKrwi.A_PLUS, Plec.KOBIETA);

        LocalDateTime teraz = LocalDateTime.now();

        Zapotrzebowanie zrealizowane = zapiszZapotrzebowanie(katowice, GrupaKrwi.ZERO_MINUS, 2, Pilnosc.KRYTYCZNA, StatusZapotrzebowania.ZREALIZOWANE, teraz.minusDays(20));

        zapiszZapotrzebowanie(katowice, GrupaKrwi.ZERO_MINUS, 1, Pilnosc.KRYTYCZNA, StatusZapotrzebowania.ZLOZONE, teraz.minusHours(5));
        zapiszZapotrzebowanie(gliwice, GrupaKrwi.A_PLUS, 1, Pilnosc.PILNA, StatusZapotrzebowania.ZLOZONE, teraz.minusHours(2));

        zapiszHistorie(jan, pracownik, 12, 6, zrealizowane);
        zapiszDonacje(jan, pracownik, LocalDate.now().minusDays(180), false);
        zapiszJednostke(jan, pracownik, 100, StatusJednostki.PRZETERMINOWANA, "PL-2026-D1EX");
        zapiszJednostke(jan, pracownik, 38, StatusJednostki.DOSTEPNA, "PL-2026-D1AV");

        zapiszHistorie(maria, pracownik, 3, 1, zrealizowane);
    }

    private Uzytkownik zapiszUzytkownika(String email, String haslo, String nazwa, Rola rola) {
        return uzytkownikRepository.save(new Uzytkownik(email, koderHasel.encode(haslo), nazwa, rola, null, null));
    }

    private Uzytkownik zapiszDawce(String email, String nazwa, GrupaKrwi grupaKrwi, Plec plec) {
        return uzytkownikRepository.save(new Uzytkownik(email, koderHasel.encode("dawca123"), nazwa, Rola.ROLE_DAWCA, grupaKrwi, plec));
    }

    private Zapotrzebowanie zapiszZapotrzebowanie(Uzytkownik szpital, GrupaKrwi grupaKrwi, int liczbaJednostek, Pilnosc pilnosc, StatusZapotrzebowania status, LocalDateTime dataZlozenia) {
        Zapotrzebowanie zapotrzebowanie = new Zapotrzebowanie(szpital, grupaKrwi, liczbaJednostek, pilnosc);
        zapotrzebowanie.setStatus(status);
        zapotrzebowanie.setDataZlozenia(dataZlozenia);
        return zapotrzebowanieRepository.save(zapotrzebowanie);
    }

    private void zapiszHistorie(Uzytkownik dawca, Uzytkownik pracownik, int liczbaDonacji, int ileLatTemu, Zapotrzebowanie zapotrzebowanie) {
        LocalDate dzis = LocalDate.now();
        for (int i = 0; i < liczbaDonacji; i++) {
            LocalDate data = dzis.minusYears(ileLatTemu).plusDays(i * 65L);
            String kodWoreczka = "PL-" + data.getYear() + "-" + dawca.getId() + "H" + i;
            Donacja donacja = zapiszDonacje(dawca, pracownik, data, true);
            JednostkaKrwi jednostka = new JednostkaKrwi(kodWoreczka, donacja, StatusJednostki.WYDANA);
            jednostka.setZapotrzebowanie(zapotrzebowanie);
            jednostkaKrwiRepository.save(jednostka);
        }
    }

    private void zapiszJednostke(Uzytkownik dawca, Uzytkownik pracownik, int ileDniTemu, StatusJednostki status, String kodWoreczka) {
        Donacja donacja = zapiszDonacje(dawca, pracownik, LocalDate.now().minusDays(ileDniTemu), true);
        jednostkaKrwiRepository.save(new JednostkaKrwi(kodWoreczka, donacja, status));
    }

    private Donacja zapiszDonacje(Uzytkownik dawca, Uzytkownik pracownik, LocalDate data, boolean badanieZaliczone) {
        if (dawca.getDataOstatniejDonacji() == null || data.isAfter(dawca.getDataOstatniejDonacji())) {
            dawca.setDataOstatniejDonacji(data);
            uzytkownikRepository.save(dawca);
        }
        return donacjaRepository.save(new Donacja(dawca, pracownik, data, 450, "RCKiK Katowice", badanieZaliczone));
    }
}
