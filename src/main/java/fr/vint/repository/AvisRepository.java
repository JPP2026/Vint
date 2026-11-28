package fr.vint.repository;

import fr.vint.model.Avis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Accès BDD pour les avis
 */
@Repository
public interface AvisRepository extends JpaRepository<Avis, Long> {

    /**
     * Les avis reçus par un vendeur du plus récent au plus ancien
     *
     * @param vendeurId id du vendeur
     * @return la liste des avis
     */
    List<Avis> findByVendeur_IdOrderByDateAvisDesc(Long vendeurId);

    /**
     * Vérifie si la commande a déjà un avis
     *
     * @param commandeId id de la commande
     * @return true s'il y a déjà un avis
     */
    boolean existsByCommande_Id(Long commandeId);
}
