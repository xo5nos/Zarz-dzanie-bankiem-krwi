package pl.uczelnia.bankkrwi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uczelnia.bankkrwi.model.enums.Rola;
import pl.uczelnia.bankkrwi.repository.UzytkownikRepository;
import pl.uczelnia.bankkrwi.service.DonacjaService;
import java.security.Principal;

@Controller
@RequestMapping("/donacje")
public class DonacjaController {

    private final DonacjaService donacjaService;
    private final UzytkownikRepository uzytkownikRepository;

    public DonacjaController(DonacjaService donacjaService, UzytkownikRepository uzytkownikRepository) {
        this.donacjaService = donacjaService;
        this.uzytkownikRepository = uzytkownikRepository;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("donacje", donacjaService.wszystkieDonacje());
        model.addAttribute("dawcy", uzytkownikRepository.findByRola(Rola.ROLE_DAWCA));
        return "donacje";
    }

    @PostMapping("/zarejestruj")
    public String zarejestruj(@RequestParam Long dawcaId,
                              @RequestParam(defaultValue = "450") int objetoscMl,
                              @RequestParam String placowka,
                              @RequestParam(defaultValue = "false") boolean badanieZaliczone,
                              Principal zalogowany,
                              RedirectAttributes komunikaty) {
        try {
            donacjaService.zarejestruj(dawcaId, zalogowany.getName(), objetoscMl, placowka, badanieZaliczone);
            komunikaty.addFlashAttribute("sukces",
                badanieZaliczone
                    ? "Zarejestrowano donację i dodano nową jednostkę krwi do magazynu."
                    : "Zarejestrowano donację - odrzucona w badaniu laboratoryjnym (nie dodano do magazynu)."
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            komunikaty.addFlashAttribute("blad", e.getMessage());
        }
        return "redirect:/donacje";
    }
}
