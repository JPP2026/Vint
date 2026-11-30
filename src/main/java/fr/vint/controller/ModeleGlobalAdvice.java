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
}
