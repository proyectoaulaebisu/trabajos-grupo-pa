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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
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
    private VentaService ventaService;

    @Autowired
    private AuthUtils authUtils;

    @PostMapping("/registrarCliente")
    public String registrarCliente(@ModelAttribute("cliente") ClientesModel cliente,
            Model model,
            HttpSession session) {

        try {

            LocalDate fechaNacimiento = cliente.getFecha_nac().toLocalDate();
            if (!fechaNacimiento.isBefore(LocalDate.now())) {
                model.addAttribute("error", "La fecha de nacimiento no puede ser hoy ni futura.");
                model.addAttribute("fechaMaxima", LocalDate.now().minusDays(1).toString());
                return "registroCl";
            }

            // OPTIMIZACIÓN: Validar que el email no exista ANTES de intentar guardar
            if (clienteRepository.findByEmail(cliente.getEmail()) != null) {
                model.addAttribute("error", "Ya existe una cuenta con este correo.");
                model.addAttribute("fechaMaxima", LocalDate.now().minusDays(1).toString());
                return "registroCl";
            }

            if (clienteRepository.existsById(cliente.getId())) {
                model.addAttribute("error", "Ya existe un cliente con esa identificación.");
                return "registroCl";
            }

            cliente.setRol("Cliente");

            double saldo = Math.random() * 250000 + 50000;
            saldo = Math.round(saldo * 100.0) / 100.0;
            cliente.setSaldo(saldo);

            cliente.setContrasena_enc(passwordEncoder.encode(cliente.getContrasena()));
            cliente.setContrasena(null);

            CarritoModel carrito = new CarritoModel();
            carrito.setCostoCarrito(0.0f);
            carritoRepository.save(carrito);

            cliente.setCarrito(carrito);
            clienteRepository.save(cliente);

            return "redirect:/login?registered";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error al registrar el cliente: " + e.getMessage());
            model.addAttribute("fechaMaxima", LocalDate.now().minusDays(1).toString());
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
    public String menuInicio(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size,
            Model model, 
            HttpSession session) {
        
        // OPTIMIZACIÓN: Usar paginación en lugar de cargar TODOS los productos
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductoModel> productosPage = productoRepository.findActivosWithPagination(pageable);
        
        List<ProductoDto> productosCatalogo = new ArrayList<>();
        for (ProductoModel producto : productosPage.getContent()) {
            List<TallaEnum> tallasDisponibles = producto.getTallasCantidades().stream()
                    .filter(pt -> pt.getCantidad() > 0)
                    .map(pt -> pt.getTalla())
                    .collect(Collectors.toList());

            List<Integer> calzadoTallasDisponibles = producto.getTallasCantidades().stream()
                    .filter(pt -> pt.getCantidad() > 0)
                    .map(pt -> pt.getTallaCalzado())
                    .collect(Collectors.toList());

            if (!tallasDisponibles.isEmpty() || !calzadoTallasDisponibles.isEmpty()) {
                productosCatalogo.add(new ProductoDto(producto, tallasDisponibles, calzadoTallasDisponibles));
            }
        }

        model.addAttribute("productos", productosCatalogo);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productosPage.getTotalPages());
        model.addAttribute("totalItems", productosPage.getTotalElements());

        return "Menu_Inicio";
    }

    @GetMapping("/catalogo")
    public String catalogo(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size,
            Model model) {
        
        // OPTIMIZACIÓN: Usar paginación en lugar de cargar TODOS los productos
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductoModel> productosPage = productoRepository.findActivosWithPagination(pageable);
        
        List<ProductoDto> productosCatalogo = new ArrayList<>();
        for (ProductoModel producto : productosPage.getContent()) {
            List<TallaEnum> tallasDisponibles = producto.getTallasCantidades().stream()
                    .filter(pt -> pt.getCantidad() > 0)
                    .map(pt -> pt.getTalla())
                    .collect(Collectors.toList());

            List<Integer> calzadoTallasDisponibles = producto.getTallasCantidades().stream()
                    .filter(pt -> pt.getCantidad() > 0)
                    .map(pt -> pt.getTallaCalzado())
                    .collect(Collectors.toList());

            if (!tallasDisponibles.isEmpty() || !calzadoTallasDisponibles.isEmpty()) {
                productosCatalogo.add(new ProductoDto(producto, tallasDisponibles, calzadoTallasDisponibles));
            }
        }

        model.addAttribute("productos", productosCatalogo);
        model.addAttribute("categoriaCalzado", CategoriaEnum.Calzado);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productosPage.getTotalPages());
        model.addAttribute("totalItems", productosPage.getTotalElements());
        
        return "catalogo";
    }

    /**
     * Muestra el perfil del cliente logueado.
     * Solo accesible para usuarios con rol CLIENT.
     * Si el usuario es Admin/Asesor o no autenticado, redirige al login.
     */
    @GetMapping("/perfil")
    public String verPerfil(@AuthenticationPrincipal Object user, Model model, HttpSession session) {
        ClientesModel cliente = authUtils.getCliente(user);

        if (cliente == null) {
            // El usuario no es cliente (puede ser Admin/Asesor o no autenticado)
            return "redirect:/login";
        }

        model.addAttribute("cliente", cliente);
        model.addAttribute("nombre", cliente.getNombre() != null ? cliente.getNombre() : "");
        model.addAttribute("email", cliente.getEmail() != null ? cliente.getEmail() : "");
        model.addAttribute("telefono", cliente.getTelefono() != null ? cliente.getTelefono() : "");
        model.addAttribute("direccion", cliente.getDireccion() != null ? cliente.getDireccion() : "");
        model.addAttribute("documento", cliente.getDocumento() != null ? cliente.getDocumento() : "");

        // Format fecha_nac as string in dd/MM/yyyy format
        String fechaNacStr = "";
        if (cliente.getFecha_nac() != null) {
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
            java.time.LocalDate localDate = cliente.getFecha_nac().toLocalDate();
            fechaNacStr = localDate.format(formatter);
        }
        model.addAttribute("fecha_nac", fechaNacStr);
        model.addAttribute("fecha_nac_raw", cliente.getFecha_nac());

        // Format saldo as string with currency
        Double saldoValue = cliente.getSaldo();
        Double saldo = (saldoValue != null) ? saldoValue : 0.0;
        String saldoFormato = String.format("$%.2f", saldo).replace(".", ",").replace(",", ".");
        model.addAttribute("saldo", saldoFormato);
        model.addAttribute("saldo_raw", saldo);

        List<com.example.demo.Model.VentaModel> pedidos = ventaService.getVentasByCliente(cliente);
        model.addAttribute("pedidos", pedidos != null ? pedidos : new ArrayList<>());

        return "perfilCliente";
    }

    @PostMapping("/editarPerfil")
    public String editarPerfil(@AuthenticationPrincipal Object user,
            @RequestParam("documento") String documento,
            @RequestParam("telefono") String telefono,
            @RequestParam("direccion") String direccion,
            @RequestParam("fecha_nac") String fecha_nac,
            RedirectAttributes redirectAttributes) {

        ClientesModel cliente = authUtils.getCliente(user);

        if (cliente != null) {
            cliente.setTelefono(telefono);
            if (fecha_nac != null && !fecha_nac.isEmpty()) {
                cliente.setFecha_nac(java.sql.Date.valueOf(fecha_nac));
            }
            cliente.setDireccion(direccion);
            cliente.setDocumento(documento);

            clienteRepository.save(cliente);
            redirectAttributes.addFlashAttribute("successMessage", "¡Perfil actualizado exitosamente!");

            return "redirect:/perfil";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "No se encontró el cliente.");
            return "redirect:/perfil";
        }
    }

    @PostMapping("/recargarSaldo")
    public String recargarSaldo(HttpSession session,
            @RequestParam("monto") double monto,
            String email, Model model) {

        ClientesModel cliente = clienteRepository.findByEmail(email);

        if (cliente != null) {
            double nuevoSaldo = cliente.getSaldo() + monto;
            cliente.setSaldo(nuevoSaldo);

            clienteRepository.save(cliente);

            return "redirect:/Menu_Inicio";
        } else {
            model.addAttribute("error", "No se encontró el cliente.");
            return "perfilCliente";
        }

    }
}
