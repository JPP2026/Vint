package fr.vint.controller;

import fr.vint.config.ConnexionInterceptor;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.model.StatutCommande;
import fr.vint.service.CommandeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Suivi des commandes côté acheteur et côté vendeur
 */
@Controller
@RequestMapping("/compte")
public class CommandeController {

    private final CommandeService commandeService;

    /**
     * @param commandeService service commandes
     */
    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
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
}
