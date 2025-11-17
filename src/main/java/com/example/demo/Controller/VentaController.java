package com.example.demo.Controller;

import com.example.demo.Model.*;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Service.VentaService;
import com.example.demo.Service.AuthUtils;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@Controller
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private CarritoRepository carritoRepository;
    
    @Autowired
    private ClientesRepository clientesRepository;
    
    @Autowired
    private AuthUtils authUtils;

    // ------------------- MOSTRAR FACTURA (PRE-VENTA) -------------------
    @GetMapping("/factura")
    public String verFactura(
            @AuthenticationPrincipal Object user,
            HttpSession session,
            Model model) {

        // 1. Obtener cliente por cualquier método de login
        ClientesModel cliente = authUtils.getCliente(user);

        // 2. Si no hay login → redirigir al login
        if (cliente == null) {
            // Verificar si hay carrito temporal
            CarritoModel carritoTemp = (CarritoModel) session.getAttribute("carritoTemporal");
            if (carritoTemp == null || carritoTemp.getCarritoProductos() == null || 
                carritoTemp.getCarritoProductos().isEmpty()) {
                model.addAttribute("error", "Tu carrito está vacío. Agrega productos antes de continuar.");
                return "redirect:/catalogo";
            }
            return "redirect:/login";
        }

        // 3. Si es cliente logueado, migrar carrito temporal si existe
        authUtils.migrarCarritoTemporalACliente(cliente, session);
        
        // RECARGAR cliente para obtener el carrito actualizado
        cliente = clientesRepository.findById(cliente.getId()).orElse(cliente);

        // 4. Obtener carrito
        CarritoModel carrito = cliente.getCarrito();
        
        // RECARGAR el carrito desde la BD para obtener los productos actualizados
        if (carrito != null) {
            carrito = carritoRepository.findById(carrito.getId()).orElse(carrito);
        }
        
        if (carrito == null || carrito.getCarritoProductos().isEmpty()) {
            model.addAttribute("error", "Tu carrito está vacío.");
            model.addAttribute("carrito", new CarritoModel());
            return "factura";
        }

        // 5. Calcular total
        double total = carrito.getCarritoProductos()
                .stream()
                .mapToDouble(item -> item.getProducto().getPrecio() * item.getCantidad())
                .sum();

        carrito.setCostoCarrito((float) total);
        carritoRepository.save(carrito);

        // 6. Enviar datos a la vista
        model.addAttribute("carrito", carrito);
        model.addAttribute("clienteSaldo", cliente.getSaldo());

        return "factura";
    }

    // ------------------- PROCESAR VENTA -------------------
    @PostMapping("/procesar-venta")
    @PreAuthorize("hasRole('Cliente')")
    public String procesarVenta(@AuthenticationPrincipal Object user, RedirectAttributes redirectAttributes) {
        ClientesModel cliente = authUtils.getCliente(user);

        try {
            VentaModel venta = ventaService.procesarNuevaVenta(cliente);
            redirectAttributes.addFlashAttribute("successMessage", 
                "¡Compra realizada con éxito! Su pedido #" + venta.getVentaId() + " está " + venta.getEstado().name() + ".");
            return "redirect:/catalogo";
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/factura";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ocurrió un error inesperado al procesar la venta.");
            return "redirect:/factura";
        }
    }

    // ------------------- SIMULAR PAGO (VISTA INTERMEDIA) -------------------
    @PostMapping("/simular-pago")
    @PreAuthorize("hasRole('Cliente')")
    public String simularPago(@AuthenticationPrincipal Object user, Model model) {
        ClientesModel cliente = authUtils.getCliente(user);

        CarritoModel carrito = cliente.getCarrito();

        model.addAttribute("carrito", carrito);
        model.addAttribute("clienteSaldo", cliente.getSaldo());
        return "pagoSimulado";
    }

    // ------------------- GESTIÓN DE PEDIDOS (ADMIN) -------------------
    @GetMapping("/pedidos")
    @PreAuthorize("hasAnyRole('Administrador','Asesor')")
    public String gestionPedidos(Model model) {
        List<VentaModel> ventas = ventaService.getTodasLasVentasOrdenadasDesc();
        
        model.addAttribute("ventas", ventas);
        
        LocalDateTime hoyInicio = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime hoyFin = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59).withNano(999999999);

        long ventasHoy = ventas.stream()
            .filter(v -> v.getFechaCreacion().isAfter(hoyInicio) && v.getFechaCreacion().isBefore(hoyFin))
            .count();
        
        double ventasTotal = ventas.stream()
            .mapToDouble(VentaModel::getTotal)
            .sum();
            
        model.addAttribute("ventasHoy", ventasHoy);
        model.addAttribute("ventasTotal", ventasTotal);
        model.addAttribute("totalPedidos", ventas.size());
        model.addAttribute("estadosDisponibles", EstadoVentaEnum.values());

        return "pedidos";
    }

    // ------------------- API PARA CAMBIAR ESTADO DE PEDIDO (ADMIN) -------------------
    @PostMapping("/pedidos/cambiar-estado")
    @PreAuthorize("hasAnyRole('Administrador','Asesor')")
    @ResponseBody
    public String cambiarEstadoPedido(@RequestParam Long ventaId, 
                                      @RequestParam String nuevoEstado,
                                      @RequestParam(required = false) String fecha) {
        try {
            EstadoVentaEnum estadoEnum = EstadoVentaEnum.valueOf(nuevoEstado);
            LocalDateTime fechaParam = null;
            if (fecha != null && !fecha.isEmpty()) {
                try {
                    fechaParam = LocalDateTime.parse(fecha);
                } catch (DateTimeParseException e) {
                    return "error: Formato de fecha inválido. Use YYYY-MM-DDTHH:MM:SS";
                }
            }
            ventaService.actualizarEstadoVenta(ventaId, estadoEnum, fechaParam);
            return "success";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return "error: " + e.getMessage();
        } catch (Exception e) {
            return "error: Ocurrió un error inesperado al cambiar el estado del pedido.";
        }
    }
    
    // ------------------- VISTA DE PEDIDOS DEL CLIENTE -------------------
    @GetMapping("pedidosCliente")
    @PreAuthorize("hasRole('Cliente')")
    public String verMisPedidos(@AuthenticationPrincipal Object user, Model model) {
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) {
            return "redirect:/login";
        }

        List<VentaModel> misVentas = ventaService.getVentasByCliente(cliente);
        model.addAttribute("misPedidos", misVentas);
        return "misPedidos";
    }

    // ------------------- DETALLE DE UN PEDIDO ESPECÍFICO DEL CLIENTE -------------------
    @GetMapping("/pedidosCliente/{ventaId}")
    @PreAuthorize("hasRole('Cliente')")
    public String verDetalleMiPedido(@AuthenticationPrincipal Object user, @PathVariable Long ventaId, Model model, RedirectAttributes redirectAttributes) {
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) {
            return "redirect:/login";
        }

        Optional<VentaModel> optVenta = ventaService.getVentaById(ventaId);
        if (optVenta.isEmpty() || !optVenta.get().getCliente().getId().equals(cliente.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Pedido no encontrado o no te pertenece.");
            return "redirect:/mis-pedidos";
        }

        model.addAttribute("venta", optVenta.get());
        return "detalleMiPedido";
    }

        @PostMapping("/pedidosCliente/{ventaId}/cancelar")
    @PreAuthorize("hasRole('Cliente')")
    public String cancelarMiPedido(@AuthenticationPrincipal Object user, @PathVariable Long ventaId, RedirectAttributes redirectAttributes) {
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) {
            return "redirect:/login";
        }

        try {
            ventaService.cancelarVentaCliente(ventaId, cliente);
            redirectAttributes.addFlashAttribute("successMessage", "El pedido #" + ventaId + " ha sido cancelado y tu saldo ha sido reembolsado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al cancelar el pedido: " + e.getMessage());
        }

        return "redirect:/pedidosCliente";
    }

    // ------------------- VER DETALLES DE PEDIDO (ADMIN) -------------------
    @GetMapping("/pedidos/{ventaId}/detalles")
    @PreAuthorize("hasAnyRole('Administrador', 'Asesor')")
    public String verDetallesPedidoAdmin(@PathVariable Long ventaId, Model model, RedirectAttributes redirectAttributes) {
        Optional<VentaModel> optVenta = ventaService.getVentaById(ventaId);
        if (optVenta.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Pedido no encontrado.");
            return "redirect:/pedidos";
        }

        model.addAttribute("venta", optVenta.get());
        return "detallesPedido";
    }
}