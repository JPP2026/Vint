package fr.vint.controller;

import fr.vint.config.ConnexionInterceptor;
import fr.vint.dto.ParametresForm;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.service.UtilisateurService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Espace "Mon compte" -> paramètres du compte
 */
@Controller
@RequestMapping("/compte")
public class CompteController {

    private final UtilisateurService utilisateurService;

    /**
     * Constructeur CompteController
     * 
     * @param utilisateurService service utilisateurs
     */
    public CompteController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /**
     * renvoie vers la première rubrique
     *
     * @return redirection vers mes commandes
     */
    @GetMapping
    public String compte() {
        return "redirect:/compte/commandes";
    }

    /**
     * formulaire pré-rempli avec le compte et le profil
     *
     * @param moi   utilisateur connecté
     * @param model le modèle
     * @return la vue compte/parametres
     */
    @GetMapping("/parametres")
    public String parametres(@SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi,Model model) {
        model.addAttribute("parametresForm", ParametresForm.depuis(utilisateurService.getUtilisateur(moi.getId())));
        model.addAttribute("menuActif", "parametres");
        return "compte/parametres";
    }

    /**
     * enregistre les modifications
     *
     * @param form    les valeurs saisies
     * @param erreurs résultat de la validation
     * @param moi     utilisateur connecté
     * @param session la session HTTP
     * @param model   le modèle
     * @param flash   messages flash
     * @return redirection vers les paramètres
     */
    @PostMapping("/parametres")
    public String enregistrerParametres(@Valid @ModelAttribute("parametresForm") ParametresForm form,BindingResult erreurs,@SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi,HttpSession session,Model model,RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            model.addAttribute("menuActif", "parametres");
            return "compte/parametres";
        }
        UtilisateurPublic misAJour = utilisateurService.modifierParametres(moi.getId(), form);
        session.setAttribute(ConnexionInterceptor.UTILISATEUR_SESSION, misAJour);
        flash.addFlashAttribute("succes", "Paramètres enregistrés");
        return "redirect:/compte/parametres";
    }
}
