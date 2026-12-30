package pl.uczelnia.bankkrwi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LogowanieController {

    @GetMapping("/")
    public String stronaGlowna() {
        return "redirect:/magazyn";
    }

    @GetMapping("/login")
    public String logowanie() {
        return "login";
    }
}
