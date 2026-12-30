package pl.uczelnia.bankkrwi.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import pl.uczelnia.bankkrwi.dto.JakoscKrwiDto;
import pl.uczelnia.bankkrwi.dto.PozycjaRankinguDto;
import pl.uczelnia.bankkrwi.dto.StatystykiDawcyDto;
import pl.uczelnia.bankkrwi.model.Uzytkownik;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.Odznaka;
import pl.uczelnia.bankkrwi.model.enums.Rola;
import pl.uczelnia.bankkrwi.model.enums.StatusJednostki;
import pl.uczelnia.bankkrwi.model.enums.StatusZapotrzebowania;
import pl.uczelnia.bankkrwi.repository.DonacjaRepository;
import pl.uczelnia.bankkrwi.repository.JednostkaKrwiRepository;
import pl.uczelnia.bankkrwi.repository.UzytkownikRepository;
import pl.uczelnia.bankkrwi.repository.ZapotrzebowanieRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatystykiService {

    private final JednostkaKrwiRepository jednostkaKrwiRepository;
    private final DonacjaRepository donacjaRepository;
    private final ZapotrzebowanieRepository zapotrzebowanieRepository;
    private final UzytkownikRepository uzytkownikRepository;

    public StatystykiService(JednostkaKrwiRepository jednostkaKrwiRepository,
                             DonacjaRepository donacjaRepository,
                             ZapotrzebowanieRepository zapotrzebowanieRepository,
                             UzytkownikRepository uzytkownikRepository) {
        this.jednostkaKrwiRepository = jednostkaKrwiRepository;
        this.donacjaRepository = donacjaRepository;
        this.zapotrzebowanieRepository = zapotrzebowanieRepository;
        this.uzytkownikRepository = uzytkownikRepository;
    }

    // liczba dostępnych woreczków w każdej grupie krwi
    public Map<GrupaKrwi, Long> stanMagazynu() {
        Map<GrupaKrwi, Long> stan = new LinkedHashMap<>();
        for (GrupaKrwi grupa : GrupaKrwi.values()) {
            stan.put(grupa, jednostkaKrwiRepository.countByGrupaKrwiAndStatus(grupa, StatusJednostki.DOSTEPNA));
        }
        return stan;
    }

    // liczba dostępnych woreczków, które stracą ważność w ciągu 7 dni
    public long wygasajaceWCiagu7Dni() {
        return jednostkaKrwiRepository.countByStatusAndDataWaznosciBetween(
            StatusJednostki.DOSTEPNA, LocalDate.now(), LocalDate.now().plusDays(7)
        );
    }

    // suma ml krwi ze wszystkich donacji z zaliczonym badaniem
    public long sumaMl() {
        return donacjaRepository.sumaMl();
    }

    // liczba zrealizowanych zapotrzebowań
    public long liczbaZrealizowanych() {
        return zapotrzebowanieRepository.countByStatus(StatusZapotrzebowania.ZREALIZOWANE);
    }

    // liczba złożonych zapotrzebowań, które czekają na realizację
    public long liczbaOczekujacych() {
        return zapotrzebowanieRepository.countByStatus(StatusZapotrzebowania.ZLOZONE);
    }

    // 10 dawców z największą ilością oddanej krwi, cała historia
    public List<PozycjaRankinguDto> rankingOgolny() {
        return donacjaRepository.rankingDawcow(null, PageRequest.of(0, 10));
    }

    // 10 dawców z największą ilością oddanej krwi, ostatnie 5 lat
    public List<PozycjaRankinguDto> rankingOstatnich5Lat() {
        return donacjaRepository.rankingDawcow(LocalDate.now().minusYears(5), PageRequest.of(0, 10));
    }

    // porównanie krwi dobrej i odrzuconej
    public JakoscKrwiDto jakoscKrwi() {
        // woreczki odrzucone już w magazynie
        long odrzuconeWMagazynie = jednostkaKrwiRepository.countByStatus(StatusJednostki.ODRZUCONA);
        // donacje z zaliczonym badaniem bez woreczków odrzuconych później
        long zatwierdzone = Math.max(0, donacjaRepository.countByBadanieZaliczone(true) - odrzuconeWMagazynie);
        // donacje z niezaliczonym badaniem i woreczki odrzucone później
        long odrzucone = donacjaRepository.countByBadanieZaliczone(false) + odrzuconeWMagazynie;
        long wszystkie = zatwierdzone + odrzucone;

        // ile odrzuconych przypada na jedną zatwierdzoną
        double stosunek = zatwierdzone > 0 ? (double) odrzucone / zatwierdzone : 0.0;
        // jaki procent wszystkich stanowią odrzucone
        double procentOdrzuconych = wszystkie > 0 ? ((double) odrzucone / wszystkie) * 100.0 : 0.0;

        return new JakoscKrwiDto(
            zatwierdzone,
            odrzucone,
            wszystkie,
            Math.round(stosunek * 1000.0) / 1000.0,
            Math.round(procentOdrzuconych * 10.0) / 10.0
        );
    }

    // wszystkie statystyki jednego dawcy do jego profilu
    public StatystykiDawcyDto statystykiDawcy(Long dawcaId) {
        Uzytkownik dawca = uzytkownikRepository.findById(dawcaId)
            .filter(uzytkownik -> uzytkownik.getRola() == Rola.ROLE_DAWCA)
            .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono dawcy o ID: " + dawcaId));

        // suma ml oddanych przez dawcę
        long sumaMl = donacjaRepository.sumaMlDawcy(dawcaId);
        // woreczki dawcy wydane szpitalom
        long wydane = policzJednostki(dawcaId, StatusJednostki.WYDANA);
        // woreczki dawcy, które nadal są w magazynie
        long wMagazynie = policzJednostki(dawcaId, StatusJednostki.DOSTEPNA, StatusJednostki.ZAREZERWOWANA);
        // woreczki przeterminowane i odrzucone oraz donacje z niezaliczonym badaniem
        long wyrzucone = policzJednostki(dawcaId, StatusJednostki.PRZETERMINOWANA, StatusJednostki.ODRZUCONA)
            + donacjaRepository.countByDawcaIdAndBadanieZaliczoneFalse(dawcaId);

        Odznaka zdobyta = Odznaka.BRAK;
        Odznaka nastepna = null;
        // najwyższa zdobyta odznaka i pierwsza jeszcze niezdobyta
        for (Odznaka odznaka : Odznaka.values()) {
            if (sumaMl >= odznaka.getProgMl(dawca.getPlec())) {
                zdobyta = odznaka;
            } else if (nastepna == null) {
                nastepna = odznaka;
            }
        }

        Odznaka cel = nastepna != null ? nastepna : zdobyta;
        // ile ml trzeba oddać do następnej odznaki
        int celMl = cel.getProgMl(dawca.getPlec());
        // postęp do następnej odznaki w procentach, najwyżej 100
        int procentPostepu = (int) Math.min(100, Math.round(sumaMl * 100.0 / celMl));
        // ile ml brakuje do następnej odznaki
        long brakujeMl = Math.max(0, celMl - sumaMl);

        return new StatystykiDawcyDto(
            dawca.getNazwa(),
            dawca.getGrupaKrwi(),
            sumaMl,
            donacjaRepository.countByDawcaId(dawcaId),
            wydane,
            wyrzucone,
            wMagazynie,
            zdobyta,
            nastepna,
            celMl,
            procentPostepu,
            brakujeMl
        );
    }

    // liczba woreczków dawcy o podanych statusach
    private long policzJednostki(Long dawcaId, StatusJednostki... statusy) {
        return jednostkaKrwiRepository.countByDonacjaDawcaIdAndStatusIn(dawcaId, List.of(statusy));
    }
}
