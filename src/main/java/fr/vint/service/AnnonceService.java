package fr.vint.service;

import fr.vint.dto.AnnonceForm;
import fr.vint.exception.RessourceIntrouvableException;
import fr.vint.model.*;
import fr.vint.repository.AnnonceRepository;
import fr.vint.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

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
        return annonceRepository.findByVendeurAndStatutOrderByDatePublicationDesc(
                trouverVendeur(vendeurId), StatutAnnonce.DISPONIBLE);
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
     * Retrouve le vendeur ou lève une erreur
     * @param vendeurId id du vendeur
     * @return l'utilisateur
     */
    private Utilisateur trouverVendeur(Long vendeurId) {
        return utilisateurRepository.findById(vendeurId).orElseThrow(() -> new RessourceIntrouvableException("Vendeur " + vendeurId + " introuvable"));
    }
}
