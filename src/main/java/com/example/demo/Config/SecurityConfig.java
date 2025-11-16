package com.example.demo.Config;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import com.example.demo.Model.ClientesModel;
import com.example.demo.Repository.ClientesRepository;

@Configuration
public class SecurityConfig {

    @Autowired
    private com.example.demo.Repository.UsuarioRepository usuariorepo;

    @Autowired
    private ClientesRepository clientesrepo;

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler successHandler() {
        return (request, response, authentication) -> {

            // Ver si Spring guardó la URL original
            var savedRequest = (org.springframework.security.web.savedrequest.SavedRequest)
                    request.getSession().getAttribute("SPRING_SECURITY_SAVED_REQUEST");

            if (savedRequest != null) {
                // Regresar a la URL que intentó abrir antes del login
                String redirectUrl = savedRequest.getRedirectUrl();
                // Si viene del carrito temporal, permitir acceso
                if (redirectUrl.contains("/carrito") || redirectUrl.contains("/factura")) {
                    response.sendRedirect(redirectUrl);
                    return;
                }
            }

            // Si no había URL guardada → usar roles como antes
            var roles = authentication.getAuthorities().stream()
                    .map(r -> r.getAuthority())
                    .collect(java.util.stream.Collectors.toSet());

            if (roles.contains("ROLE_Administrador")) {
                response.sendRedirect("/vistaAdmin");
            } else if (roles.contains("ROLE_Asesor")) {
                response.sendRedirect("/vistaAdmin");
            } else if (roles.contains("ROLE_Cliente")) {
                response.sendRedirect("/Menu_Inicio");
            } else {
                response.sendRedirect("/registroCl");
            }
        };
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            ClientesModel cliente = clientesrepo.findByEmail(username);
            if (cliente != null) {
                return User.withUsername(cliente.getEmail())
                        .password(cliente.getContrasena_enc())
                        .authorities(new SimpleGrantedAuthority("ROLE_" + cliente.getRol()))
                        .build();
            }

            var usuario = usuariorepo.findByEmail(username);
            if (usuario != null) {
                return User.withUsername(usuario.getEmail())
                        .password(usuario.getContrasena_enc())
                        .authorities(new SimpleGrantedAuthority("ROLE_" + usuario.getUsrTipo()))
                        .build();
            }

            throw new UsernameNotFoundException("No hay usuario con ese correo");
        };
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public GrantedAuthoritiesMapper userAuthoritiesMapper() {
        return (authorities) -> {
            Set<GrantedAuthority> mapped = new HashSet<>(authorities);
            mapped.add(new SimpleGrantedAuthority("ROLE_USER"));
            return mapped;
        };
    }

    @Bean
    public AuthenticationManager authenticationManager(
            org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SessionRegistry sessionRegistry) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/Menu_Inicio", "/index", "/registroCl", "/registrarCliente", "/login", "/catalogo", "/carrito",
                                "/agregarAlCarrito", "/actualizar/**", "/eliminarC", "/css/**", "/img/**", "/uploads/**", "/js/**").permitAll()
                .requestMatchers("/vistaAdmin", "/formularioUsuarios", "/formularioRopa", "/formularioEdit", "/reponer")
                    .hasAnyRole("Asesor", "Administrador")
                .requestMatchers( "/factura", "/facturaCompleta").hasRole("Cliente")
                .anyRequest().authenticated()
            )

            .csrf(csrf -> csrf.ignoringRequestMatchers("/agregarAlCarrito", "/actualizar/**", "/eliminarC"))

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(successHandler())
                .failureUrl("/login?error")
                .permitAll()
            )
            .oauth2Login(oauth -> oauth
                .loginPage("/login")
                .userInfoEndpoint(userinfo -> userinfo
                    .userService(customOAuth2UserService))
                .successHandler(successHandler())
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/Menu_Inicio")
                .invalidateHttpSession(true)
                .permitAll()
            )
            .sessionManagement(sess -> sess
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .sessionFixation(fix -> fix.migrateSession())
                .invalidSessionUrl("/login?invalid")
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
                .expiredUrl("/login?expired")
                .sessionRegistry(sessionRegistry)
            )
            .exceptionHandling(ex -> ex.accessDeniedPage("/403"));

        return http.build();
    }
}
