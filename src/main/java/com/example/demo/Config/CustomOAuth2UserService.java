package com.example.demo.Config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;


@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    @Autowired 
    private CarritoRepository CarritoRepository;

    @Autowired
    private ClientesRepository clientesRepo;


    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
        OAuth2User oauth2User = delegate.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();

        String email;
        if (registrationId.equals("github")) {
            email = oauth2User.getAttribute("login") + "@github.com";
        } else{
            email = oauth2User.getAttribute("email");
        }
        String nombre = oauth2User.getAttribute("name");
        
        ClientesModel cliente = clientesRepo.findByEmail(email);

        if (cliente == null) {
            cliente = new ClientesModel();
            cliente.setEmail(email);
            cliente.setNombre(nombre);
            cliente.setRol("Cliente");
            cliente.setContrasena_enc("oauth");
            cliente.setSaldo(0);
            cliente.setDocumento("Incompleto");

            CarritoModel carrito = new CarritoModel();
            carrito.setCostoCarrito(0.0f);
            CarritoRepository.save(carrito);

            cliente.setCarrito(carrito);

            for (Long id = 1L;; id++) {
                if (!clientesRepo.existsById(id)) {
                    cliente.setId(id);
                    break;
                }
            }
            clientesRepo.save(cliente);
        }

        String rol = (cliente != null) ? cliente.getRol() : "Cliente";

        Map<String, Object> attributes = new HashMap<>(oauth2User.getAttributes());
        attributes.put("email", email);

        return new DefaultOAuth2User(
            Collections.singleton(new SimpleGrantedAuthority("ROLE_" + rol)),
            attributes,
            "email"
        );
    }       
}
