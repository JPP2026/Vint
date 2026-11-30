package fr.vint.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller de la page d'accueil
 */
@Controller
public class AccueilController {

    /**
     *Gère la page d'accueil
     *
     * @return le nom du template
     */
    @GetMapping("/")
    public String accueil() {
        return "index"; 
    }
}
