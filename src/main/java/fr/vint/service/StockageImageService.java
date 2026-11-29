package fr.vint.service;

import fr.vint.exception.VintException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

/**
 * Classe qui permet de gérer l'enregistrement des photos d'annonces sur le disque
 * on met les photos dans le dossier uploads et on garde juste le nom du fichier dans l'annonce
 */
@Service
public class StockageImageService {

    /** Extensions qu'on accepte pour les photos*/
    private static final List<String> EXTENSIONS_OK = List.of("jpg", "jpeg", "png", "webp", "gif");

    /** Dossier de stockage */
    private final Path dossier;

    /**
     * Fct qui permet d'initialise le chemin absolu du dossier de stockage des images depuis la configuration Spring
     * @param dossierUploads chemin du dossier 
     */
    public StockageImageService(@Value("${vint.dossier-uploads}") String dossierUploads) {
        this.dossier = Path.of(dossierUploads).toAbsolutePath();
    }

    /**
     * Enregistre la photo et renvoie le nom de fichier généré
     * On renomme le fichier pour éviter que deux photos s'écrasent
     *
     * @param fichier le fichier envoyé par le formulaire
     * @return le nom du fichier enregistré ou null s'il n'y avait pas de fichier
     * @throws VintException si ce n'est pas une image ou si l'écriture plante
     */
    public String enregistrer(MultipartFile fichier) {
        if (fichier == null || fichier.isEmpty()) {
            return null;
        }
        String contentType = fichier.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new VintException("Le fichier doit être une image");
        }
        String extension = extraireExtension(fichier.getOriginalFilename());
        if (!EXTENSIONS_OK.contains(extension)) {
            throw new VintException("Formats acceptés : jpg, png, webp, gif");
        }

        String nom = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(dossier); // crée uploads s'il n'existe pas encore
            fichier.transferTo(dossier.resolve(nom));
        } catch (IOException e) {
            throw new VintException("Impossible d'enregistrer la photo, réessaie");
        }
        return nom;
    }

    /**
     * Fct qui supprime une photo du disque
     * @param nom nom du fichier (peut être null)
     */
    public void supprimer(String nom) {

        if (nom == null) {
            return;
        }

        try {
            // normalize + startsWith : sécurité pour ne pas supprimer un fichier hors du dossier ("../")
            Path chemin = dossier.resolve(nom).normalize();
            if (chemin.startsWith(dossier)) {
                Files.deleteIfExists(chemin);
            }
        } catch (IOException e) {
            // le fichier restera sur le disque
        }
    }

    /**
     * Fct qui permet de récupèrer l'extension d'un nom de fichier
     * @param nomFichier nom d'origine
     * @return l'extension ou rien s'il n'y en a pas 
     */
    private String extraireExtension(String nomFichier) {
        if (nomFichier == null || !nomFichier.contains(".")) {
            return "";
        }
        return nomFichier.substring(nomFichier.lastIndexOf('.') + 1).toLowerCase();
    }
}
