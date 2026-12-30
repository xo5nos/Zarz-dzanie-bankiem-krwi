package pl.uczelnia.bankkrwi.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.Pilnosc;
import pl.uczelnia.bankkrwi.repository.ZapotrzebowanieRepository;
import pl.uczelnia.bankkrwi.service.ZapotrzebowanieService;
import java.security.Principal;

@Controller
@RequestMapping("/zapotrzebowania")
public class ZapotrzebowanieController {

    private final ZapotrzebowanieService zapotrzebowanieService;
    private final ZapotrzebowanieRepository zapotrzebowanieRepository;

    public ZapotrzebowanieController(ZapotrzebowanieService zapotrzebowanieService,
                                     ZapotrzebowanieRepository zapotrzebowanieRepository) {
        this.zapotrzebowanieService = zapotrzebowanieService;
        this.zapotrzebowanieRepository = zapotrzebowanieRepository;
    }

    @GetMapping
    public String lista(HttpServletRequest zadanie, Principal zalogowany, Model model) {
        boolean widziWszystkie = zadanie.isUserInRole("PRACOWNIK") || zadanie.isUserInRole("ADMIN");

        model.addAttribute("zapotrzebowania", widziWszystkie
            ? zapotrzebowanieRepository.wszystkieWedlugPilnosci()
            : zapotrzebowanieRepository.findBySzpitalEmailOrderByDataZlozeniaDesc(zalogowany.getName()));
        model.addAttribute("grupy", GrupaKrwi.values());
        model.addAttribute("pilnosci", Pilnosc.values());
        return "zapotrzebowania";
    }

    @PostMapping("/zloz")
    public String zloz(Principal zalogowany,
                       @RequestParam GrupaKrwi grupaKrwi,
                       @RequestParam int liczbaJednostek,
                       @RequestParam Pilnosc pilnosc,
                       RedirectAttributes komunikaty) {
        try {
            zapotrzebowanieService.zloz(zalogowany.getName(), grupaKrwi, liczbaJednostek, pilnosc);
            komunikaty.addFlashAttribute("sukces", "Zapotrzebowanie zostało złożone.");
        } catch (IllegalArgumentException e) {
            komunikaty.addFlashAttribute("blad", e.getMessage());
        }
        return "redirect:/zapotrzebowania";
    }

    @PostMapping("/zrealizuj/{id}")
    public String zrealizuj(@PathVariable Long id, RedirectAttributes komunikaty) {
        try {
            zapotrzebowanieService.zrealizuj(id);
            komunikaty.addFlashAttribute("sukces", "Zapotrzebowanie zrealizowane (wydano jednostki metodą FIFO).");
        } catch (IllegalStateException | IllegalArgumentException e) {
            komunikaty.addFlashAttribute("blad", e.getMessage());
        }
        return "redirect:/zapotrzebowania";
    }

    @PostMapping("/odrzuc/{id}")
    public String odrzuc(@PathVariable Long id, RedirectAttributes komunikaty) {
        try {
            zapotrzebowanieService.odrzuc(id);
            komunikaty.addFlashAttribute("sukces", "Zapotrzebowanie zostało odrzucone.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            komunikaty.addFlashAttribute("blad", e.getMessage());
        }
        return "redirect:/zapotrzebowania";
    }
}
