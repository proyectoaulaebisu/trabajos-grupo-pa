package com.example.demo.Controller;

import com.example.demo.Model.*;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Service.VentaService;
import com.example.demo.Service.AuthUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    private AuthUtils authUtils;

    // ------------------- MOSTRAR FACTURA (PRE-VENTA) -------------------
    @GetMapping("/factura")
    public String verFactura(
            @AuthenticationPrincipal Object user,
            Model model) {

        ClientesModel cliente = authUtils.getCliente(user);

        if (cliente == null) {
            return "redirect:/login?redirect=factura";
        }

        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null || carrito.getCarritoProductos().isEmpty()) {
            model.addAttribute("error", "Tu carrito está vacío.");
            model.addAttribute("carrito", new CarritoModel());
            return "factura";
        }

        double total = carrito.getCarritoProductos()
                .stream()
                .mapToDouble(item -> item.getProducto().getPrecio() * item.getCantidad())
                .sum();

        carrito.setCostoCarrito((float) total);
        carritoRepository.save(carrito);

        model.addAttribute("carrito", carrito);
        model.addAttribute("clienteSaldo", cliente.getSaldo());

        return "factura";
    }

    // ------------------- PROCESAR VENTA -------------------
    @PostMapping("/procesar-venta")
    @PreAuthorize("hasRole('Cliente')")
    public String procesarVenta(@AuthenticationPrincipal Object user, 
                                @RequestParam(value = "shippingType", defaultValue = "standard") String shippingType,
                                RedirectAttributes redirectAttributes) {
        ClientesModel cliente = authUtils.getCliente(user);

        try {
            // Calcular costo de envío basado en tipo seleccionado (en miles)
            double costoEnvio = "express".equalsIgnoreCase(shippingType) ? 7000.0 : 0.0;
            VentaModel venta = ventaService.procesarNuevaVenta(cliente, costoEnvio);
            redirectAttributes.addFlashAttribute("successMessage", 
                "¡Compra finalizada con éxito! Número de pedido: #" + venta.getVentaId() + ". Revise su perfil para más detalles.");
            redirectAttributes.addFlashAttribute("ventaId", venta.getVentaId());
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
    @GetMapping("/simular-pago")
    @PreAuthorize("hasRole('Cliente')")
    public String simularPago(@AuthenticationPrincipal Object user, 
                              @RequestParam(value = "shippingType", defaultValue = "standard") String shippingType,
                              Model model) {
        ClientesModel cliente = authUtils.getCliente(user);

        CarritoModel carrito = cliente.getCarrito();
        
        // Calcular el total con el envío
        double costoEnvio = "express".equalsIgnoreCase(shippingType) ? 7000.0 : 0.0;
        double totalConEnvio = carrito.getCostoCarrito() + costoEnvio;

        model.addAttribute("carrito", carrito);
        model.addAttribute("clienteSaldo", cliente.getSaldo());
        model.addAttribute("costoEnvio", costoEnvio);
        model.addAttribute("totalConEnvio", totalConEnvio);
        model.addAttribute("shippingType", shippingType);
        return "pagoSimulado";
    }

    // ------------------- GESTIÓN DE PEDIDOS (ADMIN) -------------------
    @GetMapping("/pedidos")
    @PreAuthorize("hasAnyRole('Administrador','Asesor')")
    public String gestionPedidos(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            Model model) {
        
        // OPTIMIZACIÓN: Usar paginación en lugar de cargar TODOS los registros
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fechaCreacion"));
        Page<VentaModel> ventasPage = ventaService.getTodasLasVentasPaginadas(pageable);
        
        model.addAttribute("ventas", ventasPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", ventasPage.getTotalPages());
        model.addAttribute("totalItems", ventasPage.getTotalElements());
        
        // OPTIMIZACIÓN: Los cálculos se hacen en BD ahora en lugar de en memoria
        long ventasHoy = ventaService.contarVentasHoy();
        long pedidosPendientes = ventaService.contarVentasPorEstado(EstadoVentaEnum.PENDIENTE, EstadoVentaEnum.CONFIRMADO);
        long pedidosEntregados = ventaService.contarVentasPorEstado(EstadoVentaEnum.ENTREGADO);
        double ventasTotal = ventaService.sumarTotalVentas();
        
        model.addAttribute("ventasHoy", ventasHoy);
        model.addAttribute("pedidosPendientes", pedidosPendientes);
        model.addAttribute("pedidosEntregados", pedidosEntregados);
        model.addAttribute("ventasTotal", ventasTotal);
        model.addAttribute("totalPedidos", ventasPage.getTotalElements());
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

    // ------------------- VER DETALLES DE PEDIDO (ADMIN/ASESOR) -------------------
    @GetMapping("/pedidos/{ventaId}/detalles")
    @PreAuthorize("hasAnyRole('Administrador','Asesor')")
    public String verDetallesPedido(@PathVariable Long ventaId, Model model) {
        Optional<VentaModel> ventaOpt = ventaService.obtenerVentaPorId(ventaId);
        
        if (ventaOpt.isEmpty()) {
            return "redirect:/pedidos?error=Pedido no encontrado";
        }
        
        VentaModel venta = ventaOpt.get();
        model.addAttribute("venta", venta);
        model.addAttribute("detalles", venta.getDetalles());
        
        return "detallesPedido";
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
        model.addAttribute("misVentas", misVentas);
        return "misPedidos";
    }

    // ------------------- DETALLE DE UN PEDIDO ESPECÍFICO DEL CLIENTE -------------------
    @GetMapping("/detalleMiPedido/{ventaId}")
    @PreAuthorize("hasRole('Cliente')")
    public String verDetalleMiPedido(@AuthenticationPrincipal Object user, @PathVariable Long ventaId, Model model, RedirectAttributes redirectAttributes) {
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) {
            return "redirect:/login";
        }

        Optional<VentaModel> optVenta = ventaService.getVentaById(ventaId);
        if (optVenta.isEmpty() || !optVenta.get().getCliente().getId().equals(cliente.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Pedido no encontrado o no te pertenece.");
            return "redirect:/perfil";
        }

        model.addAttribute("venta", optVenta.get());
        return "detalleMiPedido";
    }

        @PostMapping("/detalleMiPedido/{ventaId}/cancelar")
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
}