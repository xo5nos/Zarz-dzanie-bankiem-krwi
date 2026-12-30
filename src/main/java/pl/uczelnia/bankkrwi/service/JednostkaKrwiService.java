package pl.uczelnia.bankkrwi.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import pl.uczelnia.bankkrwi.model.JednostkaKrwi;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.StatusJednostki;
import pl.uczelnia.bankkrwi.repository.JednostkaKrwiRepository;
import java.util.List;
import java.util.Set;

@Service
public class JednostkaKrwiService {

    private static final Set<String> POLA_SORTOWANIA = Set.of(
        "dataWaznosci", "dataPobrania", "grupaKrwi", "kodWoreczka", "status"
    );

    private final JednostkaKrwiRepository jednostkaKrwiRepository;

    public JednostkaKrwiService(JednostkaKrwiRepository jednostkaKrwiRepository) {
        this.jednostkaKrwiRepository = jednostkaKrwiRepository;
    }

    public List<JednostkaKrwi> szukaj(GrupaKrwi grupa, StatusJednostki status, String fraza,
                                      String sortuj, String kierunek) {
        String pole = POLA_SORTOWANIA.contains(sortuj) ? sortuj : "dataWaznosci";
        Sort.Direction porzadek = "malejaco".equalsIgnoreCase(kierunek) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return jednostkaKrwiRepository.szukaj(grupa, status, fraza.trim(), Sort.by(porzadek, pole));
    }

    public void zapisz(JednostkaKrwi jednostka) {
        boolean kodZajety = jednostkaKrwiRepository.findByKodWoreczka(jednostka.getKodWoreczka())
            .filter(istniejaca -> !istniejaca.getId().equals(jednostka.getId()))
            .isPresent();
        if (kodZajety) {
            throw new IllegalArgumentException("Jednostka o kodzie " + jednostka.getKodWoreczka() + " już istnieje.");
        }
        jednostkaKrwiRepository.save(jednostka);
    }

    public JednostkaKrwi znajdz(Long id) {
        return jednostkaKrwiRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono jednostki o ID: " + id));
    }

    public void usun(Long id) {
        jednostkaKrwiRepository.deleteById(id);
    }
}
