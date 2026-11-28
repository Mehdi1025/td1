package com.example.maintenance.securite;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/*
 * CAS "SPRING SECURITY" :
 *   Commandes 2024 Q2.3 : "Seuls les utilisateurs authentifiés peuvent créer une commande ;
 *                          la consultation des clients et des commandes reste publique."
 *   Films 2025 Q2.3     : "Seuls les utilisateurs authentifiés peuvent ajouter et supprimer un film."
 *
 * ⚠️ Dès qu'on ajoute spring-boot-starter-security SANS configuration, TOUTE l'appli est protégée
 *    (utilisateur "user", mot de passe généré affiché dans la console). On écrit donc ce bean pour
 *    préciser QUI a accès à QUOI.
 *
 * Règles lues DANS L'ORDRE : la première qui correspond s'applique → les plus précises d'abord,
 * anyRequest() en dernier.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtres(HttpSecurity http) throws Exception {
        http
            // API REST sans session ni formulaire → CSRF désactivé.
            // (Appli Thymeleaf avec formulaires : NE PAS désactiver, th:action ajoute le jeton tout seul.)
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // création et suppression : authentification obligatoire
                .requestMatchers(HttpMethod.POST, "/api/commandes", "/api/commandes/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/commandes/**").authenticated()
                // tout le reste (consultation, /employes, /stats, /api/admin protégé par @SecuredAPI) : public
                .anyRequest().permitAll())
            // Authentification HTTP Basic (en-tête Authorization: Basic base64(login:mdp)) → idéal pour une API
            .httpBasic(Customizer.withDefaults());
            // Appli avec pages Thymeleaf : ajouter .formLogin(Customizer.withDefaults()) (page /login fournie)
            //                              et .logout(l -> l.logoutSuccessUrl("/"))   (POST /logout)
        return http.build();
    }

    // Utilisateurs en mémoire (suffisant pour l'examen). {noop} = mot de passe non chiffré.
    @Bean
    public UserDetailsService utilisateurs() {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password("{noop}admin").roles("ADMIN").build(),
                User.withUsername("user").password("{noop}user").roles("USER").build());
    }
}

/*
 * VARIANTES
 *  - Films (pages MVC) : .requestMatchers("/films/nouveau", "/films/*\/supprimer").authenticated()
 *                        .requestMatchers(HttpMethod.POST, "/films/**").authenticated()
 *                        + .formLogin(Customizer.withDefaults())
 *  - Par rôle          : .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
 *  - Mot de passe chiffré :
 *        @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }
 *        User.withUsername("admin").password(encoder.encode("admin")).roles("ADMIN").build()
 *  - Bouton déconnexion Thymeleaf : <form th:action="@{/logout}" method="post"><button>Se déconnecter</button></form>
 *  - Afficher l'utilisateur connecté dans un contrôleur : paramètre "Principal principal" → principal.getName()
 */
