package fr.vint.controller;

import fr.vint.model.Utilisateur;
import fr.vint.service.AnnonceService;
import fr.vint.service.UtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Page publique d'un vendeur : son profil, sa note moyenne et ses articles 
 */
@Controller
public class VendeurController {

    private final UtilisateurService utilisateurService;
    private final AnnonceService annonceService;

    /**
     * Constructeur VendeurController
     * @param utilisateurService service utilisateurs
     * @param annonceService     service annonces
     */
    public VendeurController(UtilisateurService utilisateurService, AnnonceService annonceService) {
        this.utilisateurService = utilisateurService;
        this.annonceService = annonceService;
    }

    /**
     *profil public
     *
     * @param id    id du vendeur
     * @param model le modèle
     * @return la vue utilisateur/profil
     */
    @GetMapping("/vendeurs/{id}")
    public String profil(@PathVariable Long id, Model model) {
        Utilisateur vendeur = utilisateurService.getUtilisateur(id);
        model.addAttribute("vendeur", vendeur);
        model.addAttribute("note", vendeur.calculerNote());
        model.addAttribute("annonces", annonceService.annoncesDisponiblesDuVendeur(id));
        return "utilisateur/profil";
    }
}
