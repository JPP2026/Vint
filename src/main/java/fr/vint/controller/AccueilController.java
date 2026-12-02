package fr.vint.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import fr.vint.service.AnnonceService;
import org.springframework.ui.Model;

/**
 * Controller de la page d'accueil
 */
@Controller
public class AccueilController {

    private final AnnonceService annonceService;

    /**
     * Constructeur
     * @param annonceService service des annonces
     */
    public AccueilController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    /**
     * Gére la page d'accueil avec les catégories et les dernières annonces
     *
     * @param model le modèle transmis à la vue
     * @return le nom du template
     */
    @GetMapping("/")
    public String accueil(Model model) {
        model.addAttribute("compteurs", annonceService.compterParCategorie());
        model.addAttribute("nouveautes", annonceService.dernieresAnnonces(8));
        return "index";
    }
}
