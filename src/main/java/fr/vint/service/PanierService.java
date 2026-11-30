package fr.vint.service;

import fr.vint.exception.RessourceIntrouvableException;
import fr.vint.exception.VintException;
import fr.vint.model.Annonce;
import fr.vint.model.Panier;
import fr.vint.model.Utilisateur;
import fr.vint.repository.AnnonceRepository;
import fr.vint.repository.PanierRepository;
import fr.vint.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logique métier du panier : ajout, retrait, comptage
 */
@Service
public class PanierService {

    private final PanierRepository panierRepository;
    private final AnnonceRepository annonceRepository;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * @param panierRepository      repo des paniers
     * @param annonceRepository     repo des annonces
     * @param utilisateurRepository repo des utilisateurs
     */
    public PanierService(PanierRepository panierRepository,
                         AnnonceRepository annonceRepository,
                         UtilisateurRepository utilisateurRepository) {
        this.panierRepository = panierRepository;
        this.annonceRepository = annonceRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Récupère le panier de l'utilisateur crée à l'inscription, le crée s'il n'existe pas
     *
     * @param utilisateurId id de l'utilisateur
     * @return son panier
     */
    @Transactional
    public Panier getPanier(Long utilisateurId) {
        return panierRepository.findByProprietaire_Id(utilisateurId)
                .orElseGet(() -> {
                    Utilisateur u = utilisateurRepository.findById(utilisateurId)
                            .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable"));
                    Panier p = new Panier(u);
                    u.setPanier(p);
                    return panierRepository.save(p);
                });
    }

    /**
     * Ajoute une annonce au panier en vérifiant les 3 règles métier
     *
     * @param utilisateurId id de l'utilisateur connecté
     * @param annonceId     id de l'annonce
     * @throws VintException si une règle n'est pas respectée
     */
    @Transactional
    public void ajouter(Long utilisateurId, Long annonceId) {
        Annonce annonce = trouverAnnonce(annonceId);
        if (annonce.appartientA(utilisateurId)) {
            throw new VintException("Tu ne peux pas acheter ton propre article");
        }
        if (!annonce.estAchetable()) {
            throw new VintException("Cet article n'est plus disponible"); //vendu ou vendeur en vacances
        }
        boolean ajoute = getPanier(utilisateurId).ajouter(annonce);
        if (!ajoute) {
            throw new VintException("Cet article est déjà dans ton panier");
        }
    }

    /**
     * Retire une annonce du panier
     *
     * @param utilisateurId id de l'utilisateur connecté
     * @param annonceId     id de l'annonce
     */
    @Transactional
    public void retirer(Long utilisateurId, Long annonceId) {
        getPanier(utilisateurId).retirer(trouverAnnonce(annonceId));
    }

    /**
     * Nombre d'articles dans le panier
     *
     * @param utilisateurId id de l'utilisateur
     * @return le nombre d'articles, 0 si pas de panier
     */
    @Transactional(readOnly = true)
    public int compterArticles(Long utilisateurId) {
        return panierRepository.findByProprietaire_Id(utilisateurId)
                .map(p -> p.getAnnonces().size())
                .orElse(0);
    }

    /**
     * @param annonceId id
     * @return l'annonce
     */
    private Annonce trouverAnnonce(Long annonceId) {
        return annonceRepository.findById(annonceId)
                .orElseThrow(() -> new RessourceIntrouvableException("Annonce introuvable"));
    }
}
