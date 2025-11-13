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

import com.example.demo.Model.ClientesModel;
import com.example.demo.Repository.ClientesRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    @Autowired
    private ClientesRepository clientesRepo;

    @Autowired
    private HttpSession session;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
        OAuth2User oauth2User = delegate.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();

        String email;
        if (registrationId.equals("github")) {
            email = oauth2User.getAttribute("login") + "@github.com"; // pseudo-email temporal
        } else{
            email = oauth2User.getAttribute("email");
        }
        String nombre = oauth2User.getAttribute("name");
        
        
        ClientesModel cliente = clientesRepo.findByEmail(email);
        if (cliente == null) {
            session.setAttribute("oauthEmail", email);
            session.setAttribute("oauthName", nombre);
            session.setAttribute("oauthPendiente", true);
        } else {
            session.removeAttribute("oauthPendiente");
        }

        String rol = (cliente != null) ? cliente.getRol() : "Cliente";
        
        Map<String, Object> attributes = new HashMap<>(oauth2User.getAttributes());
        attributes.put("email", email); // garantiza que siempre exista

        return new DefaultOAuth2User(
            Collections.singleton(new SimpleGrantedAuthority("ROLE_" + rol)),
            attributes,
            "email"
        );
    }
}
