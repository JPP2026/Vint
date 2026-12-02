package fr.vint.controller;

import fr.vint.config.ConnexionInterceptor;
import fr.vint.dto.AnnonceForm;
import fr.vint.dto.UtilisateurPublic;
import fr.vint.exception.VintException;
import fr.vint.model.*;
import fr.vint.service.AnnonceService;
import fr.vint.service.PanierService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cette classe permet de gèrer les pages de la boutique et des annonces
 */
@Controller
public class AnnonceController {

    private final AnnonceService annonceService;
    private final PanierService panierService;

    /**
     * @param annonceService service des annonces
     * @param panierService  service du panier (pour savoir si l'article y est déjà)
     */
    public AnnonceController(AnnonceService annonceService, PanierService panierService) {
        this.annonceService = annonceService;
        this.panierService = panierService;
    }

    /**
     * Affiche la boutique avec les annonces correspondant aux filtres choisis
     * Les filtres sont facultatifs et leurs valeurs sont conservées sur la page après la recherche
     * @param q texte recherché
     * @param type catégorie
     * @param taille taille
     * @param prixMax prix maximum
     * @param tri ordre de tri
     * @param model le modèle
     * @return la vue annonce/boutique
     */
    @GetMapping("/boutique")
    public String boutique(@RequestParam(required = false) String q, @RequestParam(required = false) TypeVetement type, @RequestParam(required = false) TailleVetement taille, @RequestParam(required = false) BigDecimal prixMax, @RequestParam(defaultValue = "recent") String tri, Model model) {
        model.addAttribute("annonces", annonceService.rechercher(q, type, taille, prixMax, tri));
        // on renvoie les filtres à la vue pour garder les champs remplis
        model.addAttribute("q", q);
        model.addAttribute("typeChoisi", type);
        model.addAttribute("tailleChoisie", taille);
        model.addAttribute("prixMax", prixMax);
        model.addAttribute("tri", tri);
        model.addAttribute("tailles", TailleVetement.values());
        return "annonce/boutique";
    }

    /**
     * la fiche détaillée d'un article
     * @param id id de l'annonce
     * @param moi utilisateur connecté
     * @param model le modèle
     * @return la vue annonce/detail
     */
    @GetMapping("/annonces/{id}")
    public String detail(@PathVariable Long id, @SessionAttribute(name = ConnexionInterceptor.UTILISATEUR_SESSION, required = false) UtilisateurPublic moi, Model model) {
        Annonce annonce = annonceService.getAnnonce(id);
        model.addAttribute("annonce", annonce);
        boolean dansPanier = false;
        if (moi != null) {
            dansPanier = panierService.getPanier(moi.getId()).getAnnonces().contains(annonce);
        }
        model.addAttribute("dansPanier", dansPanier);
        model.addAttribute("estProprietaire", moi != null && annonce.appartientA(moi.getId()));
        // quelques autres articles du même vendeur
        List<Annonce> autres = annonceService.annoncesDisponiblesDuVendeur(annonce.getVendeur().getId()).stream().filter(a -> !a.getId().equals(id)).limit(4).toList();
        model.addAttribute("autresDuVendeur", autres);
        return "annonce/detail";
    }

    /**
     * GET /annonces/nouvelle : formulaire vide pour vendre un article
     * @param model le modèle
     * @return la vue annonce/formulaire
     */
    @GetMapping("/annonces/nouvelle")
    public String formulaireCreation(Model model) {
        model.addAttribute("annonceForm", new AnnonceForm());
        model.addAttribute("annonceId", null); // null = création
        ajouterListes(model);
        return "annonce/formulaire";
    }

    /**
     * POST /annonces/nouvelle : publie l'annonce
     * @param form les champs du formulaire
     * @param erreurs résultat de la validation
     * @param photo la photo 
     * @param moi  l'utilisateur connecté 
     * @param model le modèle
     * @param flash messages flash
     * @return redirection vers la fiche de la nouvelle annonce
     */
    @PostMapping("/annonces/nouvelle")
    public String creer(@Valid @ModelAttribute("annonceForm") AnnonceForm form, BindingResult erreurs, @RequestParam(required = false) MultipartFile photo, @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, Model model, RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            model.addAttribute("annonceId", null);
            ajouterListes(model);
            return "annonce/formulaire";
        }
        try {
            Annonce a = annonceService.creer(moi.getId(), form, photo);
            flash.addFlashAttribute("succes", "Ton annonce est en ligne !");
            return "redirect:/annonces/" + a.getId();
        } catch (VintException e) {
            erreurs.reject("photo", e.getMessage());
            model.addAttribute("annonceId", null);
            ajouterListes(model);
            return "annonce/formulaire";
        }
    }

    /**
     * formulaire pré-rempli
     * @param id id de l'annonce
     * @param moi utilisateur connecté
     * @param model le modèle
     * @param flash messages flash
     * @return la vue annonce/formulaire, ou redirection si pas le droit
     */
    @GetMapping("/annonces/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, Model model, RedirectAttributes flash) {
        Annonce annonce = annonceService.getAnnonce(id);
        if (!annonce.appartientA(moi.getId())) {
            flash.addFlashAttribute("erreur", "Tu ne peux modifier que tes propres annonces");
            return "redirect:/annonces/" + id;
        }
        model.addAttribute("annonceForm", AnnonceForm.depuis(annonce));
        model.addAttribute("annonceId", id);
        model.addAttribute("photoActuelle", annonce.getPhoto());
        ajouterListes(model);
        return "annonce/formulaire";
    }

    /**
     * enregistre les modifications
     * @param id id de l'annonce
     * @param form nouvelles valeurs
     * @param erreurs résultat de la validation
     * @param photo nouvelle photo
     * @param moi utilisateur connecté
     * @param model le modèle
     * @param flash messages flash
     * @return redirection vers la fiche, ou le formulaire s'il y a des erreurs de saisie
     */
    @PostMapping("/annonces/{id}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("annonceForm") AnnonceForm form, BindingResult erreurs, @RequestParam(required = false) MultipartFile photo,
                           @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, Model model, RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            model.addAttribute("annonceId", id);
            ajouterListes(model);
            return "annonce/formulaire";
        }
        try {
            annonceService.modifier(id, moi.getId(), form, photo);
            flash.addFlashAttribute("succes", "Annonce mise à jour");
        } catch (VintException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/annonces/" + id;
    }

    /**
     * Cette fonction sert a mettre dans le modèle les valeurs des listes déroulantes du formulaire.
     * @param model le modèle
     */
    private void ajouterListes(Model model) {
        model.addAttribute("types", TypeVetement.values());
        model.addAttribute("tailles", TailleVetement.values());
        model.addAttribute("couleurs", CouleurVetement.values());
        model.addAttribute("etats", EtatVetement.values());
        model.addAttribute("genres", Genre.values());
    }

    /**
     * supprime l'annonce
     *
     * @param id    id de l'annonce
     * @param moi   utilisateur connecté
     * @param flash messages flash
     * @return redirection vers "Mes annonces"
     */
    @PostMapping("/annonces/{id}/supprimer")
    public String supprimer(@PathVariable Long id, @SessionAttribute(ConnexionInterceptor.UTILISATEUR_SESSION) UtilisateurPublic moi, RedirectAttributes flash) {
        try {
            annonceService.supprimer(id, moi.getId());
            flash.addFlashAttribute("succes", "Annonce supprimée");
        } catch (VintException e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/compte/annonces";
    }
}
