package fr.vint.controller;

import fr.vint.config.ConnexionInterceptor;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.exception.VintException;
import fr.vint.model.Commande;
import fr.vint.service.CommandeService;
import fr.vint.service.PanierService;
import fr.vint.service.UtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Pages du panier : affichage, ajout et retrait d'articles
 */
@Controller
@RequestMapping("/panier")
public class PanierController {

    private final PanierService panierService;
    private final CommandeService commandeService;
    private final UtilisateurService utilisateurService;

    /**
     * @param panierService      service panier
     * @param commandeService    service commandes
     * @param utilisateurService service utilisateurs (pour l'adresse)
     */
    public PanierController(PanierService panierService, CommandeService commandeService, UtilisateurService utilisateurService) {
        this.panierService = panierService;
        this.commandeService = commandeService;
        this.utilisateurService = utilisateurService;
    }

    /**
     * Le contenu du panier et le récapitulatif
     *
     * @param moi   utilisateur connecté
     * @param model le modèle
     * @return la vue panier
     */
    @GetMapping
    public String afficher(@SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, Model model) {
        model.addAttribute("panier", panierService.getPanier(moi.getId()));
        model.addAttribute("adresse", utilisateurService.getUtilisateur(moi.getId()).getAdresse());
        return "panier";
    }

    /**
     * Ajoute un article
     *
     * @param annonceId id de l'annonce
     * @param moi       utilisateur connecté
     * @param flash     messages flash
     * @return redirection vers la fiche de l'article
     */
    @PostMapping("/ajouter/{annonceId}")
    public String ajouter(@PathVariable Long annonceId, @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, RedirectAttributes flash) {
        try {
            panierService.ajouter(moi.getId(), annonceId);
            flash.addFlashAttribute("succes", "Article ajouté au panier");
        } catch (VintException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/annonces/" + annonceId;
    }

    /**
     * Bouton poubelle dans le panier
     *
     * @param annonceId id de l'annonce
     * @param moi       utilisateur connecté
     * @return redirection vers le panier
     */
    @PostMapping("/retirer/{annonceId}")
    public String retirer(@PathVariable Long annonceId, @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi) {
        panierService.retirer(moi.getId(), annonceId);
        return "redirect:/panier";
    }

    /**
     * Crée une commande par vendeur et vide le panier
     *
     * @param moi   utilisateur connecté
     * @param flash messages flash
     * @return redirection vers "Mes commandes" si ok, sinon vers le panier avec l'erreur
     */
    @PostMapping("/commander")
    public String commander(@SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, RedirectAttributes flash) {
        try {
            List<Commande> commandes = commandeService.passerCommande(moi.getId());
            String message = commandes.size() == 1 ? "Commande validée, merci !" : "Merci ! Ton panier a été découpé en " + commandes.size() + " commandes (une par vendeur)";
            flash.addFlashAttribute("succes", message);
            return "redirect:/compte/commandes";
        } catch (VintException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/panier";
        }
    }
}
