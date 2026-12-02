package fr.vint.controller;

import fr.vint.config.ConnexionInterceptor;
import fr.vint.dto.AvisForm;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.exception.VintException;
import fr.vint.model.StatutCommande;
import fr.vint.service.AvisService;
import fr.vint.service.CommandeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Suivi des commandes côté acheteur et côté vendeur
 */
@Controller
@RequestMapping("/compte")
public class CommandeController {

    private final CommandeService commandeService;
    private final AvisService avisService;

    /**
     * @param commandeService service commandes
     * @param avisService     service avis
     */
    public CommandeController(CommandeService commandeService, AvisService avisService) {
        this.commandeService = commandeService;
        this.avisService = avisService;
    }

    /**
     * Mes achats avec la frise de suivi
     *
     * @param moi   utilisateur connecté
     * @param model le modèle
     * @return la vue compte/commandes
     */
    @GetMapping("/commandes")
    public String mesCommandes(@SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, Model model) {
        model.addAttribute("commandes", commandeService.commandesDeLAcheteur(moi.getId()));
        model.addAttribute("etapes", StatutCommande.values());
        model.addAttribute("menuActif", "commandes");
        return "compte/commandes";
    }

    /**
     * Les commandes à envoyer en tant que vendeur
     *
     * @param moi   utilisateur connecté
     * @param model le modèle
     * @return la vue compte/ventes
     */
    @GetMapping("/ventes")
    public String mesVentes(@SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, Model model) {
        model.addAttribute("ventes", commandeService.ventesDuVendeur(moi.getId()));
        model.addAttribute("etapes", StatutCommande.values());
        model.addAttribute("menuActif", "ventes");
        return "compte/ventes";
    }

    /**
     * Le vendeur passe la commande à l'étape suivante
     *
     * @param id    id de la commande
     * @param moi   utilisateur connecté
     * @param flash messages flash
     * @return redirection vers "Mes ventes"
     */
    @PostMapping("/ventes/{id}/avancer")
    public String avancer(@PathVariable Long id, @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, RedirectAttributes flash) {
        try {
            var commande = commandeService.avancerStatut(id, moi.getId());
            flash.addFlashAttribute("succes", "Commande n°" + id + " : " + commande.getStatut().getLibelle().toLowerCase());
        } catch (VintException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/compte/ventes";
    }

    /**
     * détail d'une commande (+ formulaire d'avis si livrée)
     *
     * @param id    id de la commande
     * @param moi   utilisateur connecté
     * @param model le modèle
     * @return la vue compte/commande-detail
     */
    @GetMapping("/commandes/{id}")
    public String detail(@PathVariable Long id, @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, Model model) {
        model.addAttribute("commande", commandeService.getCommande(id, moi.getId()));
        model.addAttribute("etapes", StatutCommande.values());
        model.addAttribute("avisForm", new AvisForm());
        model.addAttribute("menuActif", "commandes");
        return "compte/commande-detail";
    }

    /**
     * laisse un avis sur le vendeur
     *
     * @param id      id de la commande
     * @param form    note + commentaire
     * @param erreurs résultat de la validation
     * @param moi     utilisateur connecté
     * @param flash   messages flash
     * @return redirection vers le détail de la commande
     */
    @PostMapping("/commandes/{id}/avis")
    public String laisserAvis(@PathVariable Long id, @Valid @ModelAttribute AvisForm form, BindingResult erreurs, @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            flash.addFlashAttribute("erreur", "Avis invalide : la note doit être entre 1 et 5");
            return "redirect:/compte/commandes/" + id;
        }
        try {
            avisService.laisserAvis(id, moi.getId(), form);
            flash.addFlashAttribute("succes", "Merci pour ton avis !");
        } catch (VintException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/compte/commandes/" + id;
    }
}
