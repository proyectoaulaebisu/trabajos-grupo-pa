package com.example.demo.Controller;

import com.example.demo.DTO.ProductoDto;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Model.UsuarioModel;
import com.example.demo.Model.TipoUsuario;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Repository.ProductoRepository;

import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ClientesController extends SessionController {

    @Autowired
    private ClientesRepository clienteRepository;

    @Autowired
    private ProductoRepository productoRepository;


    @PostMapping("/registrarCliente")
    public String registrarCliente(@ModelAttribute("cliente") ClientesModel cliente, Model model) {
        
        LocalDate fechaNacimiento = cliente.getFecha_nac().toLocalDate();
        if (!fechaNacimiento.isBefore(LocalDate.now())) {
        model.addAttribute("error", "La fecha de nacimiento no puede ser hoy ni futura.");
        model.addAttribute("fechaMaxima", LocalDate.now().minusDays(1).toString());
        return "registroCl";
    }

        cliente.setRol("CLIENTE");

        double saldo = Math.random() * 250000 + 50000;
        saldo = Math.round(saldo * 100.0) / 100.0; 

        cliente.setSaldo(saldo);
        clienteRepository.save(cliente);
        return "redirect:/login";
    }


    @GetMapping("/registroCl")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("cliente", new ClientesModel());

        LocalDate ayer = LocalDate.now().minusDays(1);
        model.addAttribute("fechaMaxima", ayer.toString()); // formatea yyyy-MM-dd

        return "registroCl";
    }

    @GetMapping("/Menu_Inicio")
    public String menuInicio(HttpSession session, Model model) {
        UsuarioModel usuario = (UsuarioModel) session.getAttribute("usuarioLogueado");
        ClientesModel cliente = (ClientesModel) session.getAttribute("clienteLogueado");
        
        // Agregar la información de la sesión al modelo
        model.addAttribute("usuarioLogueado", usuario);
        model.addAttribute("cliente", cliente);
        model.addAttribute("sesionActiva", usuario != null || cliente != null);
        
        // Si el usuario es admin o asesor, marcar como admin
        if (usuario != null && 
            (usuario.getUsrTipo() == TipoUsuario.Administrador || 
             usuario.getUsrTipo() == TipoUsuario.Asesor)) {
            model.addAttribute("esAdmin", true);
        }
        
        List<ProductoModel> productos = productoRepository.findAll();
        List<ProductoDto> productosCatalogo = new ArrayList<>();

        for (ProductoModel producto : productos) {
            List<TallaEnum> tallasDisponibles = producto.getTallasCantidades().stream()
                .filter(pt -> pt.getCantidad() > 0)
                .map(pt -> pt.getTalla())
                .collect(Collectors.toList());

            if (!tallasDisponibles.isEmpty()) {
                productosCatalogo.add(new ProductoDto(producto, tallasDisponibles));
            }
        }

        model.addAttribute("productos", productosCatalogo);

        return "Menu_Inicio";
    }

    
}
