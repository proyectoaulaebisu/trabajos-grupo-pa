package com.example.demo.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.Model.ClientesModel;
import com.example.demo.Repository.ClientesRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class OAuth2Controller {
    
    @Autowired
    private ClientesRepository clientesRepo;

    @GetMapping("/CompletarRegistro")
    public String formulario(Model model, HttpSession session, ClientesModel cliente) {       
        cliente = new ClientesModel();
        cliente.setEmail((String) session.getAttribute("oauthEmail"));
        cliente.setNombre((String) session.getAttribute("oauthName"));

        model.addAttribute("cliente", cliente);
        model.addAttribute("nombre", cliente.getNombre());
        model.addAttribute("email", cliente.getEmail());
        return "registroCloAuth";
    }

    @PostMapping("/guardarClienteOAuth")
    public String guardarCliente(ClientesModel cliente, HttpSession session,
    @RequestParam("documento") String documento,
    @RequestParam("telefono") String telefono,
    @RequestParam("direccion") String direccion,
    @RequestParam("fecha_nac") String fecha_nac) {    
        
        String email = (String) session.getAttribute("oauthEmail");

        cliente = clientesRepo.findByEmail(email);
        cliente.setDocumento(documento);
        cliente.setTelefono(telefono);
        cliente.setDireccion(direccion);
        cliente.setFecha_nac(java.sql.Date.valueOf(fecha_nac));

        clientesRepo.save(cliente);
        session.removeAttribute("oauthEmail");
        session.removeAttribute("oauthName");

        return "redirect:/Menu_Inicio";
    }
}
