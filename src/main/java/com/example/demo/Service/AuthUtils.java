package com.example.demo.Service;

import com.example.demo.Model.ClientesModel;
import com.example.demo.Repository.ClientesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

@Component
public class AuthUtils {

    @Autowired
    private ClientesRepository clientesRepository;

    // Método único que detecta automáticamente el tipo de autenticación
    public ClientesModel getCliente(Object principal) {
        if (principal == null) return null;

        String email = null;

        if (principal instanceof UserDetails userDetails) {
            // Login clásico (user/password)
            email = userDetails.getUsername();
        } else if (principal instanceof OAuth2User oauthUser) {
            // Login con Google u otro OAuth2 provider
            email = (String) oauthUser.getAttribute("email");
        }

        if (email == null) return null;

        // Si tu repositorio devuelve directamente ClientesModel:
        return clientesRepository.findByEmail(email);

        // Si devuelve Optional<ClientesModel>:
        // return clientesRepository.findByEmail(email).orElse(null);
    }
}
