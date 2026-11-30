package fr.vint.controller;

import fr.vint.config.ConnexionInterceptor;
import fr.vint.dto.ConnexionDTO;
import fr.vint.dto.InscriptionDTO;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.exception.VintException;
import fr.vint.service.UtilisateurService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Gère l'authentification (inscription,connexion et déconnexion)
 */
@Controller
public class AuthController {

    private final UtilisateurService utilisateurService;

    /**
     * Constructeur AuthController
     * @param utilisateurService service des utilisateurs
     */
    public AuthController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    //------Méthodes pour inscription------- 

    /**
     * affiche le formulaire d'inscription
     *
     * @param model le modèle
     * @return la vue auth/register
     */
    @GetMapping("/register")
    public String formulaireInscription(Model model) {
        // objet vide que Thymeleaf va remplir avec th:field
        model.addAttribute("inscription", new InscriptionDTO());
        return "auth/register";
    }

    /**
     * crée le compte puis connecte directement l'utilisateur
     * 
     * @param dto      les données saisies
     * @param erreurs  résultat de la validation
     * @param session  la session HTTP
     * @param flash    pour passer un message à la page suivante après la redirection
     * @return redirection vers l'accueil ou réaffichage du formulaire si erreur
     */
    @PostMapping("/register")
    public String inscrire(@Valid @ModelAttribute("inscription") InscriptionDTO dto,BindingResult erreurs,HttpSession session,RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            return "auth/register"; // on réaffiche le formulaire avec les messages d'erreur
        }
        try {
            UtilisateurPublic u = utilisateurService.inscrire(dto);
            session.setAttribute(ConnexionInterceptor.UTILISATEUR_SESSION, u);
            flash.addFlashAttribute("succes", "Bienvenue sur Vint " + u.getNom() + " !");
            return "redirect:/";
        } catch (VintException e) {
            // erreur métier (email déjà pris, mots de passe différents) -> on l'affiche en haut du formulaire
            erreurs.reject("inscription", e.getMessage());
            return "auth/register";
        }
    }

    //---------Méthode pour la connexion---------


    /**
     * affiche le formulaire de connexion
     *
     * @param model le modèle
     * @return la vue auth/login
     */
    @GetMapping("/login")
    public String formulaireConnexion(Model model) {
        model.addAttribute("connexion", new ConnexionDTO());
        return "auth/login";
    }

    /**
     * vérifie les identifiants et met l'utilisateur public en session
     *
     * @param dto     email + mot de passe
     * @param erreurs résultat de la validation
     * @param session la session HTTP
     * @param flash   messages flash
     * @return redirection vers l'accueil si ok, sinon le formulaire avec l'erreur
     */
    @PostMapping("/login")
    public String connecter(@Valid @ModelAttribute("connexion") ConnexionDTO dto,BindingResult erreurs,HttpSession session,RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            return "auth/login";
        }
        try {
            UtilisateurPublic u = utilisateurService.connecter(dto);
            session.setAttribute(ConnexionInterceptor.UTILISATEUR_SESSION, u);
            flash.addFlashAttribute("succes", "Content de te revoir " + u.getNom() + " !");
            return "redirect:/";
        } catch (VintException e) {
            erreurs.reject("connexion", e.getMessage());
            return "auth/login";
        }
    }


    //-----------Méthode de déconnexion------------

     /**
     * détruit la session
     *
     * @param session la session HTTP
     * @param flash   messages flash
     * @return redirection vers l'accueil
     */
    @GetMapping("/logout")
    public String deconnecter(HttpSession session, RedirectAttributes flash) {
        // invalidate() supprime tout ce qu'il y a dans la session
        session.invalidate();
        flash.addFlashAttribute("succes", "Tu es bien déconnecté·e, à bientôt !");
        return "redirect:/";
    }

}
