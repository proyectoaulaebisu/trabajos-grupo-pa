package com.example.demo.Config;

import java.io.IOException;
import java.util.stream.Collectors;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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


import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration

public class SecurityConfig {
    
    @Autowired
    private ClientesRepository clientesrepo;

    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public AuthenticationSuccessHandler successHandler(){
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                               org.springframework.security.core.Authentication authentication)
                                                throws IOException, ServletException{
                Set<String> roles = authentication.getAuthorities().stream()
                                                    .map(GrantedAuthority::getAuthority)
                                                    .collect(Collectors.toSet());
                if(roles.contains("ROLE_Administrador")){
                    response.sendRedirect("/vistaAdmin");
                } else if (roles.contains("ROLE_Cliente")){
                    response.sendRedirect("/Menu_Inicio");
                } else if (roles.contains("ROLE_Asesor")){
                    response.sendRedirect("/vistaAdmin");
                } else {
                    response.sendRedirect("/");
                }                              
            }
        };
    }


    @Bean
    public UserDetailsService userDetailsService(){
        return username ->{
        ClientesModel cliente = clientesrepo.findByEmail(username);

        if(cliente ==null){
            throw new UsernameNotFoundException("No hay usuario");
        }
        return User.withUsername(cliente.getEmail())
                .password(cliente.getContrasena_enc())
                .roles(cliente.getRol())
                .build();
    };
    }

@Bean
  public SessionRegistry sessionRegistry() {
    return new SessionRegistryImpl();
  }


// para detectar login/logout y sesiones expiradas
    @Bean
    public GrantedAuthoritiesMapper userAuthoritiesMapper() {
        return (authorities) -> {
        Set<GrantedAuthority> mapped = new HashSet<>(authorities);
        mapped.add(new SimpleGrantedAuthority("ROLE_USER"));
        return mapped;
        };
    }
        

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
      SessionRegistry sessionRegistry) throws Exception{
        http
            .authorizeHttpRequests(authj -> authj
            .requestMatchers("/","/Menu_Inicio","/index","/registroCl","/login","/css/**","/img/**").permitAll()
            .requestMatchers("/vistaAdmin","/formularioUsuarios","/formularioRopa","/formularioEdit","/reponer").hasAnyRole("Asesor","Administrador")
            .requestMatchers("/carrito","/factura","/facturaCompleta").hasRole("Cliente")
            .anyRequest().authenticated()
            )
            .formLogin(form -> form
            .loginPage("/login")
            .loginProcessingUrl("/login")
            .successHandler(successHandler())
            .failureUrl("/login?error")
            .permitAll()
            )
            .logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/Menu_Inicio")
            .permitAll()
            )
            .oauth2Login(oauth -> oauth
            .loginPage("/login")
            .userInfoEndpoint(ui -> ui.userAuthoritiesMapper(userAuthoritiesMapper()))
            .defaultSuccessUrl("/user/home", true)
            )
            .sessionManagement(sess -> sess
            .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED) // Se crea sesión solo si es necesaria
            .sessionFixation(fix -> fix.migrateSession()) // evita robo de sesión cambiando el ID tras login
            .invalidSessionUrl("/login?invalid")// Si la sesión es inválida
            .maximumSessions(1)// Máximo 1 sesión por usuario.
            .maxSessionsPreventsLogin(false)// Si intenta abrir otra expira la anterior
            .expiredUrl("/login?expired")// Si expira redirige a esta pagina
            .sessionRegistry(sessionRegistry)// para llevar control de accesos
            )

            .exceptionHandling(ex -> ex.accessDeniedPage("/403"));
            return http.build();
            
    }
}
