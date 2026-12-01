package fr.vint.service;

import fr.vint.exception.RessourceIntrouvableException;
import fr.vint.exception.VintException;
import fr.vint.model.*;
import fr.vint.repository.CommandeRepository;
import fr.vint.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Logique métier des commandes : paiement du panier et suivi de livraison
 * On découpe le panier en une commande par vendeur, on fige les prix, on marque les articles comme vendus et on les retire des paniers des autres
 */
@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PanierService panierService;

    /**
     * @param commandeRepository    repo des commandes
     * @param utilisateurRepository repo des utilisateurs
     * @param panierService         service du panier
     */
    public CommandeService(CommandeRepository commandeRepository, UtilisateurRepository utilisateurRepository, PanierService panierService) {
        this.commandeRepository = commandeRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.panierService = panierService;
    }

    /**
     * Paie le panier
     * Tout dans une seule transaction, si une erreur arrive au milieu rien n'est enregistré
     *
     * @param acheteurId id de l'utilisateur connecté
     * @return les commandes créées (une par vendeur)
     * @throws VintException si pas d'adresse, panier vide ou article plus dispo
     */
    @Transactional
    public List<Commande> passerCommande(Long acheteurId) {
        Utilisateur acheteur = utilisateurRepository.findById(acheteurId).orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable"));

        if (acheteur.getAdresse() == null || acheteur.getAdresse().isBlank()) {
            throw new VintException("Ajoute une adresse de livraison dans tes paramètres avant de commander");
        }

        Panier panier = panierService.getPanier(acheteurId);
        if (panier.estVide()) {
            throw new VintException("Ton panier est vide");
        }

        // On revérifie que tout est encore achetable
        for (Annonce a : panier.getAnnonces()) {
            if (!a.estAchetable()) {
                throw new VintException("« " + a.getTitre() + " » n'est plus disponible, retire-le de ton panier");
            }
        }

        // On regroupe les articles par vendeur : id du vendeur -> ses articles
        Map<Long, List<Annonce>> parVendeur = panier.getAnnonces().stream().collect(Collectors.groupingBy(a -> a.getVendeur().getId(), LinkedHashMap::new, Collectors.toList()));

        // Une commande par vendeur
        List<Commande> commandes = new ArrayList<>();
        List<Annonce> achetees = new ArrayList<>();
        for (List<Annonce> articles : parVendeur.values()) {
            Utilisateur vendeur = articles.get(0).getVendeur();
            Commande commande = commandeRepository.save(new Commande(acheteur, vendeur));

            BigDecimal montant = BigDecimal.ZERO;
            for (Annonce a : articles) {
                montant = montant.add(a.getPrix());
                commande.ajouterAnnonce(a); // passe aussi l'annonce en VENDUE
                achetees.add(a);
            }
            commande.setMontantArticles(montant);
            commande.setFraisLivraison(Panier.FRAIS_PAR_COLIS);
            commandes.add(commande);
        }

        // Les articles vendus sont retirés de tous les paniers
        for (Annonce a : achetees) {
            for (Panier p : new ArrayList<>(a.getPaniers())) {
                p.retirer(a);
            }
        }
        return commandes;
    }

    /**
     * "Mes commandes" : les achats de l'utilisateur
     *
     * @param acheteurId id de l'acheteur
     * @return ses commandes
     */
    @Transactional(readOnly = true)
    public List<Commande> commandesDeLAcheteur(Long acheteurId) {
        return commandeRepository.findByAcheteur_IdOrderByDateCommandeDesc(acheteurId);
    }

    /**
     * "Mes ventes" : les commandes reçues par le vendeur
     *
     * @param vendeurId id du vendeur
     * @return ses ventes
     */
    @Transactional(readOnly = true)
    public List<Commande> ventesDuVendeur(Long vendeurId) {
        return commandeRepository.findByVendeur_IdOrderByDateCommandeDesc(vendeurId);
    }

    /**
     * Récupère une commande en vérifiant que l'utilisateur a le droit de la voir
     *
     * @param commandeId    id de la commande
     * @param utilisateurId id de l'utilisateur connecté
     * @return la commande
     */
    @Transactional(readOnly = true)
    public Commande getCommande(Long commandeId, Long utilisateurId) {
        Commande c = commandeRepository.findById(commandeId).orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable"));
        boolean concerne = c.getAcheteur().getId().equals(utilisateurId) || c.getVendeur().getId().equals(utilisateurId);
        if (!concerne) {
            throw new RessourceIntrouvableException("Commande introuvable");
        }
        return c;
    }

    /**
     * Le vendeur fait avancer la commande d'une étape (préparation, expédition, livraison)
     *
     * @param commandeId id de la commande
     * @param vendeurId  id de l'utilisateur connecté
     * @return la commande mise à jour
     * @throws VintException si ce n'est pas le vendeur ou si c'est déjà livré
     */
    @Transactional
    public Commande avancerStatut(Long commandeId, Long vendeurId) {
        Commande c = getCommande(commandeId, vendeurId);
        if (!c.getVendeur().getId().equals(vendeurId)) {
            throw new VintException("Seul le vendeur peut mettre à jour le suivi");
        }
        if (!c.avancer()) {
            throw new VintException("Cette commande est déjà livrée");
        }
        return c;
    }
}
