package fr.vint.service;

import fr.vint.dto.AnnonceForm;
import fr.vint.exception.RessourceIntrouvableException;
import fr.vint.exception.VintException;
import fr.vint.model.*;
import fr.vint.repository.AnnonceRepository;
import fr.vint.repository.UtilisateurRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gère la logique métier des annonces : recherche, publication, modification et suppression
 */
@Service
public class AnnonceService {

    /** Prix max utilisé quand l'utilisateur ne remplit pas le filtre */
    private static final BigDecimal PRIX_MAX_DEFAUT = new BigDecimal("1000000");

    private final AnnonceRepository annonceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final StockageImageService stockageImageService;

    /**
     * Constructeur
     * @param annonceRepository repo des annonces
     * @param utilisateurRepository repo des utilisateurs (pour retrouver le vendeur)
     * @param stockageImageService service des photos
     */
    public AnnonceService(AnnonceRepository annonceRepository, UtilisateurRepository utilisateurRepository, StockageImageService stockageImageService) {
        this.annonceRepository = annonceRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.stockageImageService = stockageImageService;
    }

    /**
     * Fct qui permet de rechercher des annonces pour la boutique
     * 
     * @param recherche texte libre
     * @param type catégorie
     * @param taille taille
     * @param prixMax prix max
     * @param tri "recent", "prix-asc" ou "prix-desc"
     * @return les annonces trouvées
     */
    @Transactional(readOnly = true)
    public List<Annonce> rechercher(String recherche, TypeVetement type, TailleVetement taille,BigDecimal prixMax, String tri) {
        String texte;
        if (recherche == null) {
            texte = "";
        } else {
            texte = recherche.trim();
        }

        List<TypeVetement> types;
        if (type == null) {
            types = List.of(TypeVetement.values());
        } else {
            types = List.of(type);
        }

        List<TailleVetement> tailles;
        if (taille == null) {
            tailles = List.of(TailleVetement.values());
        } else {
            tailles = List.of(taille);
        }

        BigDecimal max;
        if (prixMax == null) {
            max = PRIX_MAX_DEFAUT;
        } else {
            max = prixMax;
        }

        return annonceRepository.rechercher(texte, types, tailles, max, construireTri(tri));
    }

    /**
     * Fct qui transforme l'option "Trier par" en objet Sort
     * @param tri le code du tri
     * @return le Sort correspondant
     */
    private Sort construireTri(String tri) {
        if ("prix-asc".equals(tri)) {
            return Sort.by("prix").ascending();
        }
        if ("prix-desc".equals(tri)) {
            return Sort.by("prix").descending();
        }
        return Sort.by("datePublication").descending();
    }

    /**
     * Les dernières annonces publiées
     *
     * @param nombre combien on en veut
     * @return les annonces les plus récentes
     */
    @Transactional(readOnly = true)
    public List<Annonce> dernieresAnnonces(int nombre) {
        List<Annonce> toutes = rechercher(null, null, null, null, "recent");
        return toutes.subList(0, Math.min(nombre, toutes.size()));
    }

    /**
     * Nombre d'articles disponibles pour chaque catégorie
     *
     * @return map catégorie -> nombre d'articles
     */
    @Transactional(readOnly = true)
    public Map<TypeVetement, Long> compterParCategorie() {
        Map<TypeVetement, Long> resultat = new LinkedHashMap<>();  // LinkedHashMap pour garder l'ordre de l'enum
        for (TypeVetement type : TypeVetement.values()) {
            resultat.put(type, annonceRepository.countByVetementTypeAndStatut(type, StatutAnnonce.DISPONIBLE));
        }
        return resultat;
    }

    /**
     * Fct qui va récupèrer une annonce par son id
     * @param id l'id
     * @return l'annonce
     * @throws RessourceIntrouvableException si elle n'existe pas
     */
    @Transactional(readOnly = true)
    public Annonce getAnnonce(Long id) {
        return annonceRepository.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Annonce " + id + " introuvable"));
    }

    /**
     * Toutes les annonces (pour l'API)
     *
     * @return toutes les annonces, plus récentes d'abord
     */
    @Transactional(readOnly = true)
    public List<Annonce> listerToutes() {
        return annonceRepository.findAll(Sort.by("datePublication").descending());
    }

    /**
     * Fct qui va retourner toutes les annonces d'un vendeur (vendues ou non)
     * @param vendeurId id du vendeur
     * @return ses annonces
     */
    @Transactional(readOnly = true)
    public List<Annonce> annoncesDuVendeur(Long vendeurId) {
        return annonceRepository.findByVendeurOrderByDatePublicationDesc(trouverVendeur(vendeurId));
    }

    /**
     * Les annonces encore en vente d'un vendeur (page publique du vendeur).
     * @param vendeurId id du vendeur
     * @return ses annonces disponibles
     */
    @Transactional(readOnly = true)
    public List<Annonce> annoncesDisponiblesDuVendeur(Long vendeurId) {
        return annonceRepository.findByVendeurAndStatutOrderByDatePublicationDesc(trouverVendeur(vendeurId), StatutAnnonce.DISPONIBLE);
    }

    /**
     * Publie une nouvelle annonce
     * @param vendeurId id du vendeur
     * @param form données du formulaire
     * @param photo fichier photo 
     * @return l'annonce créée
     */
    @Transactional
    public Annonce creer(Long vendeurId, AnnonceForm form, MultipartFile photo) {
        Annonce annonce = new Annonce();
        form.copierDans(annonce);
        annonce.setVendeur(trouverVendeur(vendeurId));
        annonce.setPhoto(stockageImageService.enregistrer(photo));
        return annonceRepository.save(annonce);
    }

    /**
     * Fct qui permet de modifier une annonce
     * @param annonceId id de l'annonce
     * @param vendeurId id de l'utilisateur connecté
     * @param form nouvelles valeurs
     * @param photo nouvelle photo
     * @return l'annonce modifiée
     * @throws VintException si ce n'est pas son annonce, si elle est vendue ou si la photo pose problème
     */
    @Transactional
    public Annonce modifier(Long annonceId, Long vendeurId, AnnonceForm form, MultipartFile photo) {
        Annonce annonce = getAnnonce(annonceId);
        verifierProprietaire(annonce, vendeurId);
        return appliquerModification(annonce, form, photo);
    }

    /**
     * Modifie une annonce depuis l'API REST (pas de vérification du propriétaire)
     *
     * @param annonceId id de l'annonce
     * @param form nouvelles valeurs
     * @return l'annonce modifiée
     */
    @Transactional
    public Annonce modifierViaApi(Long annonceId, AnnonceForm form) {
        return appliquerModification(getAnnonce(annonceId), form, null);
    }

    /**
     * Fct qui applique les modifications à l'annonce
     * @param annonce l'annonce à modifier
     * @param form nouvelles valeurs
     * @param photo nouvelle photo ou null
     * @return l'annonce modifiée
     */
    private Annonce appliquerModification(Annonce annonce, AnnonceForm form, MultipartFile photo) {
        if (annonce.getStatut() == StatutAnnonce.VENDUE) {
            throw new VintException("Cet article est déjà vendu, il ne peut plus être modifié");
        }
        form.copierDans(annonce);

        // si une nouvelle photo est envoyée on remplace l'ancienne et on supprime le vieux fichier
        String nouvellePhoto = stockageImageService.enregistrer(photo);
        if (nouvellePhoto != null) {
            stockageImageService.supprimer(annonce.getPhoto());
            annonce.setPhoto(nouvellePhoto);
        }
        return annonce; 
    }

    /**
     * Supprime une annonce depuis le site
     *
     * @param annonceId id de l'annonce
     * @param vendeurId id de l'utilisateur connecté
     */
    @Transactional
    public void supprimer(Long annonceId, Long vendeurId) {
        Annonce annonce = getAnnonce(annonceId);
        verifierProprietaire(annonce, vendeurId);
        supprimerAnnonce(annonce);
    }

    /**
     * Supprime une annonce depuis l'API
     *
     * @param annonceId id de l'annonce
     */
    @Transactional
    public void supprimerViaApi(Long annonceId) {
        supprimerAnnonce(getAnnonce(annonceId));
    }

    /**
     * Supprime vraiment l'annonce des favoris des paniers et de la BDD
     *
     * @param annonce l'annonce à supprimer
     */
    private void supprimerAnnonce(Annonce annonce) {
        if (annonce.getStatut() == StatutAnnonce.VENDUE) {
            // elle fait partie d'une commande, on la garde pour l'historique
            throw new VintException("Un article vendu ne peut pas être supprimé");
        }
        // copie des listes car retirerFavori/retirer modifient la liste qu'on parcourt
        for (Utilisateur fan : new ArrayList<>(annonce.getFans())) {
            fan.retirerFavori(annonce);
        }
        for (Panier panier : new ArrayList<>(annonce.getPaniers())) {
            panier.retirer(annonce);
        }
        stockageImageService.supprimer(annonce.getPhoto());
        annonceRepository.delete(annonce);
    }

    /**
     * Retrouve le vendeur ou lève une erreur
     * @param vendeurId id du vendeur
     * @return l'utilisateur
     */
    private Utilisateur trouverVendeur(Long vendeurId) {
        return utilisateurRepository.findById(vendeurId).orElseThrow(() -> new RessourceIntrouvableException("Vendeur " + vendeurId + " introuvable"));
    }

    /**
     * Fct qui vérifie que l'utilisateur connecté est bien le vendeur de l'annonce
     * @param annonce l'annonce
     * @param vendeurId id de l'utilisateur connecté
     * @throws VintException sinon
     */
    private void verifierProprietaire(Annonce annonce, Long vendeurId) {
        if (!annonce.appartientA(vendeurId)) {
            throw new VintException("Tu ne peux modifier que tes propres annonces");
        }
    }
}
