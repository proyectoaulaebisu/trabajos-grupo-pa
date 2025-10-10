package com.example.demo.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class OAuth2Controller {
    
    @Autowired
    private ClientesRepository clientesRepo;

    @Autowired
    private CarritoRepository carritoRepository;

    @GetMapping("/CompletarRegistro")
    public String formulario(Model model, HttpSession session) {
        if (session.getAttribute("oauthPendiente") == null) {
            return "redirect:/Menu_Inicio";
        }
        
        ClientesModel cliente = new ClientesModel();
        cliente.setEmail((String) session.getAttribute("oauthEmail"));
        cliente.setNombre((String) session.getAttribute("oauthName"));

        model.addAttribute("cliente", cliente);
        return "registroCloAuth";
    }

    @PostMapping("/guardarClienteOAuth")
    public String guardarCliente(ClientesModel cliente, HttpSession session) {
        String email = (String) session.getAttribute("oauthEmail");
        String nombre = (String) session.getAttribute("oauthName");

        cliente.setEmail(email);
        cliente.setNombre(nombre);
        cliente.setRol("Cliente");
        cliente.setContrasena_enc("oauth");
        cliente.setSaldo(0);


        CarritoModel carrito = new CarritoModel();
        carrito.setCostoCarrito(0.0f);
        carritoRepository.save(carrito);

        cliente.setCarrito(carrito);

        clientesRepo.save(cliente);
        session.removeAttribute("oauthEmail");
        session.removeAttribute("oauthName");
        session.removeAttribute("oauthPendiente");

        return "redirect:/Menu_Inicio";
    }
}
