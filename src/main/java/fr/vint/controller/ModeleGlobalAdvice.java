package fr.vint.controller;

import fr.vint.config.ConnexionInterceptor;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.model.TypeVetement;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * Ajoute automatiquement des données dans le modèle de toutes les pages du site
 */
@ControllerAdvice(basePackages = "fr.vint.controller")
public class ModeleGlobalAdvice {

    private final PanierService panierService;

    /**
     * @param panierService service panier
     */
    public ModeleGlobalAdvice(PanierService panierService) {
        this.panierService = panierService;
    }

    /**
     * L'utilisateur connecté, disponible dans les vues sous le nom "moi" (null si visiteur).
     *
     * @param utilisateur l'utilisateur en session
     * @return l'utilisateur connecté ou null
     */
    @ModelAttribute("moi")
    public UtilisateurPublic moi(
            @SessionAttribute(name = ConnexionInterceptor.UTILISATEUR_SESSION, required = false)
            UtilisateurPublic utilisateur) {
        return utilisateur;
    }

    /**
     * La liste des catégories pour le menu déroulant du header
     *
     * @return toutes les valeurs de TypeVetement
     */
    @ModelAttribute("categories")
    public TypeVetement[] categories() {
        return TypeVetement.values();
    }

    /**
     * Nombre d'articles dans le panier
     *
     * @param utilisateur l'utilisateur en session
     * @return le nombre d'articles (0 si pas connecté)
     */
    @ModelAttribute("nbPanier")
    public int nbPanier(
            @SessionAttribute(name = ConnexionInterceptor.UTILISATEUR_SESSION, required = false)
            UtilisateurPublic utilisateur) {
        return utilisateur == null ? 0 : panierService.compterArticles(utilisateur.getId());
    }
}
