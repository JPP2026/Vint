package fr.vint.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration de Spring MVC
 */
@Configuration //classe doit être lu au démarrage
public class WebConfig implements WebMvcConfigurer {

    /** L'intercepteur qui vérifie la session */
    private final ConnexionInterceptor connexionInterceptor;

    /**
     * Constructeur WebConfig
     *
     * @param connexionInterceptor l'intercepteur
     */
    public WebConfig(ConnexionInterceptor connexionInterceptor) {
        this.connexionInterceptor = connexionInterceptor;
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
}
