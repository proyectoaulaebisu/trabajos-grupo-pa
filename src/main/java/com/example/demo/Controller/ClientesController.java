package com.example.demo.Controller;

import com.example.demo.DTO.ProductoDto;
import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.CategoriaEnum;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Repository.ProductoRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.Service.AuthUtils;

@Controller
public class ClientesController {
    @Autowired
    private com.example.demo.Repository.CarritoRepository carritoRepository;

    @Autowired
    private ClientesRepository clienteRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Autowired
    private AuthUtils authUtils;

    @PostMapping("/registrarCliente")
    public String registrarCliente(@ModelAttribute("cliente") ClientesModel cliente, Model model) {

        try{

        LocalDate fechaNacimiento = cliente.getFecha_nac().toLocalDate();
        if (!fechaNacimiento.isBefore(LocalDate.now())) {
            model.addAttribute("error", "La fecha de nacimiento no puede ser hoy ni futura.");
            model.addAttribute("fechaMaxima", LocalDate.now().minusDays(1).toString());
            return "registroCl";
        }

        // antes de guardar:
        cliente.setRol("Cliente");

        double saldo = Math.random() * 250000 + 50000;
        saldo = Math.round(saldo * 100.0) / 100.0;
        cliente.setSaldo(saldo);

        // encriptar contraseña y limpiar la pasada en claro
        cliente.setContrasena_enc(passwordEncoder.encode(cliente.getContrasena()));

        CarritoModel carrito = new CarritoModel();
        carrito.setCostoCarrito(0.0f);
        carritoRepository.save(carrito);

        cliente.setCarrito(carrito); // si el modelo tiene relación

        if (clienteRepository.existsById(cliente.getId())) {
            model.addAttribute("error", "Ya existe un cliente con esa identificación.");
            return "registroCl";
        }

        clienteRepository.save(cliente);
        return "redirect:/login";
        
    } catch (Exception e) {
        e.printStackTrace();
        model.addAttribute("error", "Error al registrar el cliente: " + e.getMessage());
        return "registroCl";
    }
}

    @GetMapping("/registroCl")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("cliente", new ClientesModel());

        LocalDate ayer = LocalDate.now().minusDays(1);
        model.addAttribute("fechaMaxima", ayer.toString()); // formatea yyyy-MM-dd

        return "registroCl";
    }

    @GetMapping("/Menu_Inicio")
    public String menuInicio(Model model) {
        // Carga los productos a la vista
        List<ProductoModel> productos = productoRepository.findAll();
        List<ProductoDto> productosCatalogo = new ArrayList<>();

        for (ProductoModel producto : productos) {
            List<TallaEnum> tallasDisponibles = producto.getTallasCantidades().stream()
                    .filter(pt -> pt.getCantidad() > 0)
                    .map(pt -> pt.getTalla())
                    .collect(Collectors.toList());

            List<Integer> calzadoTallasDisponibles = producto.getTallasCantidades().stream()
                    .filter(pt -> pt.getCantidad() > 0)
                    .map(pt -> pt.getTallaCalzado())
                    .collect(Collectors.toList());

            if (!tallasDisponibles.isEmpty()) {
                productosCatalogo.add(new ProductoDto(producto, tallasDisponibles, calzadoTallasDisponibles));
            }
        }

        model.addAttribute("productos", productosCatalogo);

        return "Menu_Inicio";
    }

    @GetMapping("/catalogo")
    public String catalogo(Model model) {
        // Cargar productos para el catálogo
        List<ProductoModel> productos = productoRepository.findAll();
        List<ProductoDto> productosCatalogo = new ArrayList<>();

        for (ProductoModel producto : productos) {

                List<Integer> calzadoTallasDisponibles = producto.getTallasCantidades().stream()
                        .filter(pt -> pt.getCantidad() > 0)
                        .map(pt -> pt.getTallaCalzado())
                        .collect(Collectors.toList());

                List<TallaEnum> tallasDisponibles = producto.getTallasCantidades().stream()
                    .filter(pt -> pt.getCantidad() > 0)
                    .map(pt -> pt.getTalla())
                    .collect(Collectors.toList());

                if (!calzadoTallasDisponibles.isEmpty()) {
                    productosCatalogo.add(new ProductoDto(producto, tallasDisponibles, calzadoTallasDisponibles));
                
            }
        }

        for(ProductoDto pdto : productosCatalogo){
            System.out.println("Producto: " + pdto.getProducto().getNombre() + " - Tallas disponibles: " + pdto.getTallasDisponibles() + " - Tallas calzado disponibles: " + pdto.getCalzadoTallasDisponibles());
        }

        model.addAttribute("productos", productosCatalogo);
        model.addAttribute("categoriaCalzado", CategoriaEnum.Calzado);
        return "catalogo";
    
    }

    @GetMapping("/perfil")
    public String mostrarPerfil(@AuthenticationPrincipal Object user, Model model) {
        ClientesModel cliente = authUtils.getCliente(user);
        
        if (cliente == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("cliente", cliente);
        return "perfil";
    }
}


