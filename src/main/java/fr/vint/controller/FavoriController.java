package fr.vint.controller;

import fr.vint.config.ConnexionInterceptor;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.exception.VintException;
import fr.vint.service.UtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Gestion des favoris
 */
@Controller
public class FavoriController {

    private final UtilisateurService utilisateurService;

    /**
     * Constructeur
     * @param utilisateurService service des utilisateurs
     */
    public FavoriController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /**
     * POST /favoris/{annonceId} : clic sur le cœur va ajouter ou retirer le favori puis renvoie sur la page où était l'utilisateur
     *
     * @param annonceId id de l'annonce
     * @param moi utilisateur connecté
     * @param referer page d'où vient la requête
     * @param flash messages flash
     * @return redirection vers la page précédente
     */
    @PostMapping("/favoris/{annonceId}")
    public String basculer(@PathVariable Long annonceId, @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, @RequestHeader(value = "Referer", required = false) String referer, RedirectAttributes flash) {
        try {
            utilisateurService.basculerFavori(moi.getId(), annonceId);
        } catch (VintException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        }
        return Redirections.versPagePrecedente(referer, "/annonces/" + annonceId);
    }
}
