package com.example.demo.Config;

import java.io.IOException;
import java.util.stream.Collectors;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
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
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http
            .authorizeHttpRequests(auth -> auth
            .requestMatchers("/","/Menu_Inicio","/index","/registroCl","/login","/css/**","/img/**").permitAll()
            .requestMatchers("/vistaAdmin","/formularioUsuarios","/formularioRopa","/formularioEdit","/reponer").hasAnyRole("Asesor","Administrador")
            .requestMatchers("/carrito","/factura","/facturaCompleta").hasRole("Cliente")
            .anyRequest().authenticated()
            )
            .formLogin(form -> form
            .loginPage("/login")
            .loginProcessingUrl("/login")
            .successHandler(successHandler())
            //.failureUrl("login?error")
            .permitAll()
            )
            .logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/Menu_Inicio")
            .permitAll()
            );
            return http.build();
            
    }


}
