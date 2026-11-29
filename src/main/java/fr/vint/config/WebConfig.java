package fr.vint.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import java.nio.file.Path;

/**
 * Configuration de Spring MVC
 */
@Configuration //classe doit être lu au démarrage
public class WebConfig implements WebMvcConfigurer {

    /** L'intercepteur qui vérifie la session */
    private final ConnexionInterceptor connexionInterceptor;

    /** Dossier ou sont rangées les photos */
    private final String dossierUploads;

    /**
     * Constructeur WebConfig
     *
     * @param connexionInterceptor l'intercepteur
     * @param dossierUploads le dossier des photos
     */
    public WebConfig(ConnexionInterceptor connexionInterceptor, @Value("${vint.dossier-uploads}") String dossierUploads) {
        this.connexionInterceptor = connexionInterceptor;
        this.dossierUploads = dossierUploads;
    }

    /**
     * Liste des URLs qui demandent d'être connecté
     * "**" = n'importe quoi après ou "*" = un seul segment (l'id)
     *
     * @param registry registre des intercepteurs
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(connexionInterceptor)
        //ajout des chemins à intercepter
                .addPathPatterns("/compte/**","/panier/**","/favoris/**","/annonces/nouvelle","/annonces/*/modifier","/annonces/*/supprimer");
    }

    /**
     * Fct qui permet d'afficher les photos du dossier uploads sur photos
     * Elles sont ajoutées pendant que l'appli tourne
     *
     * @param registry registre des ressources statiques
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // donne un chemin du style "file:/home/.../uploads/"
        String emplacement = Path.of(dossierUploads).toAbsolutePath().toUri().toString();
        // le "/" final indique que c'est un dossier (toUri() ne le met que si le dossier existe déjà)
        if (!emplacement.endsWith("/")) {
            emplacement += "/";
        }
        registry.addResourceHandler("/photos/**").addResourceLocations(emplacement);
    }
}
