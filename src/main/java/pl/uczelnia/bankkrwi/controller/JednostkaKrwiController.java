package pl.uczelnia.bankkrwi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uczelnia.bankkrwi.model.JednostkaKrwi;
import pl.uczelnia.bankkrwi.model.enums.GrupaKrwi;
import pl.uczelnia.bankkrwi.model.enums.StatusJednostki;
import pl.uczelnia.bankkrwi.service.JednostkaKrwiService;

@Controller
@RequestMapping("/magazyn")
public class JednostkaKrwiController {

    private final JednostkaKrwiService jednostkaKrwiService;

    public JednostkaKrwiController(JednostkaKrwiService jednostkaKrwiService) {
        this.jednostkaKrwiService = jednostkaKrwiService;
    }

    @GetMapping
    public String lista(
            @RequestParam(required = false) GrupaKrwi grupa,
            @RequestParam(required = false) StatusJednostki status,
            @RequestParam(defaultValue = "") String fraza,
            @RequestParam(defaultValue = "dataWaznosci") String sortuj,
            @RequestParam(defaultValue = "rosnaco") String kierunek,
            Model model) {

        model.addAttribute("jednostki", jednostkaKrwiService.szukaj(grupa, status, fraza, sortuj, kierunek));
        model.addAttribute("grupy", GrupaKrwi.values());
        model.addAttribute("statusy", StatusJednostki.values());
        model.addAttribute("wybranaGrupa", grupa);
        model.addAttribute("wybranyStatus", status);
        model.addAttribute("fraza", fraza);
        model.addAttribute("sortuj", sortuj);
        model.addAttribute("kierunek", kierunek);
        return "magazyn";
    }

    @GetMapping("/edytuj/{id}")
    public String edytuj(@PathVariable Long id, Model model, RedirectAttributes komunikaty) {
        try {
            model.addAttribute("jednostka", jednostkaKrwiService.znajdz(id));
            model.addAttribute("grupy", GrupaKrwi.values());
            model.addAttribute("statusy", StatusJednostki.values());
            return "edycja-jednostki";
        } catch (IllegalArgumentException e) {
            komunikaty.addFlashAttribute("blad", e.getMessage());
            return "redirect:/magazyn";
        }
    }

    @PostMapping("/zapisz")
    public String zapisz(@ModelAttribute JednostkaKrwi jednostka, RedirectAttributes komunikaty) {
        try {
            jednostkaKrwiService.zapisz(jednostka);
            komunikaty.addFlashAttribute("sukces", "Zapisano jednostkę krwi: " + jednostka.getKodWoreczka());
        } catch (IllegalArgumentException e) {
            komunikaty.addFlashAttribute("blad", e.getMessage());
        }
        return "redirect:/magazyn";
    }

    @PostMapping("/usun/{id}")
    public String usun(@PathVariable Long id, RedirectAttributes komunikaty) {
        jednostkaKrwiService.usun(id);
        komunikaty.addFlashAttribute("sukces", "Usunięto jednostkę krwi o ID: " + id);
        return "redirect:/magazyn";
    }
}
