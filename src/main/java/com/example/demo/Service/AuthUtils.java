package com.example.demo.Service;

import com.example.demo.Model.ClientesModel;
import com.example.demo.Repository.ClientesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class AuthUtils {

    @Autowired
    private ClientesRepository clientesRepository;

    public ClientesModel getCliente(UserDetails userDetails) {
        if (userDetails == null) return null;
        return clientesRepository.findByEmail(userDetails.getUsername());
    }
}

