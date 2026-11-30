package fr.vint.repository;

import fr.vint.model.Annonce;
import fr.vint.model.StatutAnnonce;
import fr.vint.model.TypeVetement;
import fr.vint.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import fr.vint.model.TailleVetement;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * Accès BDD pour les annonce
 */
@Repository
public interface AnnonceRepository extends JpaRepository<Annonce, Long> {

    /**
     * Fct qui permet de rechercher des annonces dans la boutique grâce à plusieurs filtres (texte, catégorie, taille et prix)
     * Si aucun filtre n'est renseigné, toutes les annonces disponibles sont affichées, sauf celles des vendeurs en vacances
     *
     * @param recherche texte de la barre de recherche
     * @param types catégories acceptées
     * @param tailles tailles acceptées
     * @param prixMax prix maximum
     * @param tri ordre de tri
     * @return les annonces qui correspondent
     */
    @Query("""
            SELECT a FROM Annonce a
            JOIN a.vendeur v
            LEFT JOIN v.profil p
            WHERE a.statut = fr.vint.model.StatutAnnonce.DISPONIBLE
              AND (p IS NULL OR p.modeVacances = false)
              AND (LOWER(a.titre) LIKE LOWER(CONCAT('%', :recherche, '%'))
                   OR LOWER(a.vetement.marque) LIKE LOWER(CONCAT('%', :recherche, '%')))
              AND a.vetement.type IN :types
              AND a.vetement.taille IN :tailles
              AND a.prix <= :prixMax
            """)
    List<Annonce> rechercher(@Param("recherche") String recherche, @Param("types") Collection<TypeVetement> types, @Param("tailles") Collection<TailleVetement> tailles, @Param("prixMax") BigDecimal prixMax, Sort tri);

    /**
     * Toutes les annonces d'un vendeur, les plus récentes
     * @param vendeur le vendeur
     * @return ses annonces
     */
    List<Annonce> findByVendeurOrderByDatePublicationDesc(Utilisateur vendeur);

    /**
     * Liste des annonces encore en vente d'un vendeur
     * @param vendeur le vendeur
     * @param statut  disponible
     * @return ses annonces avec ce statut
     */
    List<Annonce> findByVendeurAndStatutOrderByDatePublicationDesc(Utilisateur vendeur, StatutAnnonce statut);

    /**
     * Nombre d'annonces disponibles par catégorie
     * @param type   la catégorie
     * @param statut le statut
     * @return le nb d'annonces
     */
    long countByVetementTypeAndStatut(TypeVetement type, StatutAnnonce statut);
}
