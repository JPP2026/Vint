package fr.vint.controller;

import fr.vint.model.Utilisateur;
import fr.vint.service.AnnonceService;
import fr.vint.service.AvisService;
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
    private final AvisService avisService;

    /**
     * Constructeur
     * 
     * @param utilisateurService service utilisateurs
     * @param annonceService     service annonces
     * @param avisService        service avis
     */
    public VendeurController(UtilisateurService utilisateurService, AnnonceService annonceService,
                             AvisService avisService) {
        this.utilisateurService = utilisateurService;
        this.annonceService = annonceService;
        this.avisService = avisService;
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
        model.addAttribute("avis", avisService.avisRecus(id));
        return "utilisateur/profil";
    }
}
