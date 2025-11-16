package com.example.demo.Controller;

import com.example.demo.Config.OAuth2Controller;
import com.example.demo.DTO.ProductoDto;
import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.CategoriaEnum;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Repository.ProductoRepository;
import com.example.demo.Service.VentaService;
import com.example.demo.Service.AuthUtils;

import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;



@Controller
public class ClientesController {

    OAuth2Controller oAuth2Controller = new OAuth2Controller();
    
    @Autowired
    private com.example.demo.Repository.CarritoRepository carritoRepository;

    @Autowired
    private ClientesRepository clienteRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private VentaService ventaService;
    
    @Autowired
    private AuthUtils authUtils;

    @PostMapping("/registrarCliente")
    public String registrarCliente(@ModelAttribute("cliente") ClientesModel cliente, 
                                  Model model,
                                  HttpSession session) {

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

        // GUARDAR LA CONTRASEÑA EN CLARO ANTES DE ENCRIPTARLA
        String contrasenaEnClaro = cliente.getContrasena();

        // encriptar contraseña y limpiar la pasada en claro
        cliente.setContrasena_enc(passwordEncoder.encode(cliente.getContrasena()));
        cliente.setContrasena(null); // Limpiar la contraseña en claro

        CarritoModel carrito = new CarritoModel();
        carrito.setCostoCarrito(0.0f);
        carritoRepository.save(carrito);

        cliente.setCarrito(carrito); // si el modelo tiene relación

        if (clienteRepository.findByDocumento(cliente.getDocumento()) != null) {
        // Verificar si ya existe un cliente con esa identificación
        if (clienteRepository.existsById(cliente.getId())) {
            model.addAttribute("error", "Ya existe un cliente con esa identificación.");
            return "registroCl";
        }
        }
        // Auto-login después del registro
        try {
            UsernamePasswordAuthenticationToken token = 
                new UsernamePasswordAuthenticationToken(cliente.getEmail(), contrasenaEnClaro);
            Authentication auth = authenticationManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(auth);
            session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
        } catch (Exception e) {
            // Si el auto-login falla, redirigir a login normal
            return "redirect:/login";
        }

        // Redirigir al carrito para que la migración ocurra automáticamente
        return "redirect:/carrito";
        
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
    public String menuInicio(Model model, HttpSession session) {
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
    public String verPerfil(Model model, HttpSession session, Authentication authentication) {
        Object user = authentication.getPrincipal();
        String email = null;

        if(user instanceof UserDetails usuario){
            email = usuario.getUsername();
        } else if (user instanceof OAuth2User usuario) {
            email = usuario.getAttribute("email");
        }

        ClientesModel cliente = clienteRepository.findByEmail(email);
        
        if (cliente.getDocumento().equals("Incompleto")) {
            session.setAttribute("oauthEmail", cliente.getEmail());
            session.setAttribute("oauthName", cliente.getNombre());
            return "redirect:/CompletarRegistro";
        } else{
            model.addAttribute("cliente", cliente);
            model.addAttribute("nombre", cliente.getNombre());
            model.addAttribute("email", cliente.getEmail());
        return "perfilCliente";
        }
    }
    public String verPerfil(@AuthenticationPrincipal Object user, Model model, HttpSession session) {
        ClientesModel cliente = authUtils.getCliente(user);
        
        if (cliente == null) {
            return "redirect:/login";
        }
         
        // Obtener datos del cliente
        model.addAttribute("cliente", cliente);
        model.addAttribute("nombre", cliente.getNombre());
        model.addAttribute("email", cliente.getEmail());
        model.addAttribute("saldo", cliente.getSaldo());
        
        // Obtener pedidos del cliente
        List<com.example.demo.Model.VentaModel> pedidos = ventaService.getVentasByCliente(cliente);
        model.addAttribute("pedidos", pedidos);
        
        return "perfilCliente";
    }
    

    @PostMapping("/editarPerfil")
public String editarPerfil(HttpSession session,
    @RequestParam("documento") String documento,
    @RequestParam("telefono") String telefono,
    @RequestParam("direccion") String direccion,
    @RequestParam("fecha_nac") String fecha_nac,
    String email, Model model) {

    ClientesModel clienteExistente = clienteRepository.findByEmail(email);

    if (clienteExistente != null) {
        clienteExistente.setTelefono(telefono);
        clienteExistente.setFecha_nac(java.sql.Date.valueOf(fecha_nac));
        clienteExistente.setDireccion(direccion);
        clienteExistente.setDocumento(documento);

        clienteRepository.save(clienteExistente);

        return "redirect:/Menu_Inicio";
    } else {
        model.addAttribute("error", "No se encontró el cliente.");
        return "perfilCliente";
    }
}

@PostMapping("/recargarSaldo")
    public String recargarSaldo(HttpSession session,
        @RequestParam("monto") double monto,
        String email, Model model) {

        ClientesModel cliente = clienteRepository.findByEmail(email);
            double nuevoSaldo = cliente.getSaldo() + monto;
            cliente.setSaldo(nuevoSaldo);

            clienteRepository.save(cliente);

            return "redirect:/perfil";
        
    }
}



