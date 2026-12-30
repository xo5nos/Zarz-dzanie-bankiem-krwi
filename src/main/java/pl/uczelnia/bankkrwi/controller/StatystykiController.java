package pl.uczelnia.bankkrwi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uczelnia.bankkrwi.model.Uzytkownik;
import pl.uczelnia.bankkrwi.repository.UzytkownikRepository;
import pl.uczelnia.bankkrwi.service.StatystykiService;
import java.security.Principal;

@Controller
@RequestMapping("/statystyki")
public class StatystykiController {

    private final StatystykiService statystykiService;
    private final UzytkownikRepository uzytkownikRepository;

    public StatystykiController(StatystykiService statystykiService, UzytkownikRepository uzytkownikRepository) {
        this.statystykiService = statystykiService;
        this.uzytkownikRepository = uzytkownikRepository;
    }

    @GetMapping
    public String ogolne(Model model) {
        model.addAttribute("stanMagazynu", statystykiService.stanMagazynu());
        model.addAttribute("wygasajace", statystykiService.wygasajaceWCiagu7Dni());
        model.addAttribute("sumaMl", statystykiService.sumaMl());
        model.addAttribute("zrealizowane", statystykiService.liczbaZrealizowanych());
        model.addAttribute("oczekujace", statystykiService.liczbaOczekujacych());
        model.addAttribute("rankingOgolny", statystykiService.rankingOgolny());
        model.addAttribute("rankingOstatnich5Lat", statystykiService.rankingOstatnich5Lat());
        model.addAttribute("jakosc", statystykiService.jakoscKrwi());
        return "statystyki";
    }

    @GetMapping("/dawca/{id}")
    public String dawca(@PathVariable Long id, Model model, RedirectAttributes komunikaty) {
        try {
            model.addAttribute("dawca", statystykiService.statystykiDawcy(id));
            return "statystyki-dawcy";
        } catch (IllegalArgumentException e) {
            komunikaty.addFlashAttribute("blad", e.getMessage());
            return "redirect:/statystyki";
        }
    }

    @GetMapping("/moje")
    public String moje(Principal zalogowany, Model model) {
        Uzytkownik dawca = uzytkownikRepository.findByEmail(zalogowany.getName()).orElseThrow();
        model.addAttribute("dawca", statystykiService.statystykiDawcy(dawca.getId()));
        return "statystyki-dawcy";
    }
}
