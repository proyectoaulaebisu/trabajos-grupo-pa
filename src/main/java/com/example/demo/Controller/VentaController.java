package com.example.demo.Controller;

import com.example.demo.Model.*;
import com.example.demo.Repository.*;
import com.example.demo.Service.ProductoService;
import com.example.demo.Service.AuthUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
public class VentaController {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private ClientesRepository clientesRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private AuthUtils authUtils;

    // ------------------- MOSTRAR FACTURA -------------------
    @GetMapping("/factura")
    @PreAuthorize("hasRole('Cliente')")
    public String verCarrito(@AuthenticationPrincipal Object user, Model model) {
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) return "redirect:/login";

        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null || carrito.getCarritoProductos().isEmpty()) {
            model.addAttribute("error", "Tu carrito está vacío.");
            model.addAttribute("carrito", new CarritoModel());
            return "factura";
        }

        float total = 0;
        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            total += item.getProducto().getPrecio() * item.getCantidad();
        }
        carrito.setCostoCarrito(total);
        carritoRepository.save(carrito);

        model.addAttribute("carrito", carrito);
        return "factura";
    }

    // ------------------- PROCESAR VENTA -------------------
    @PostMapping("/procesar-venta")
    @PreAuthorize("hasRole('Cliente')")
    public String procesarVenta(@AuthenticationPrincipal Object user, Model model) {
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) return "redirect:/login";

        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null || carrito.getCarritoProductos().isEmpty()) {
            return "redirect:/carrito?error=El+carrito+está+vacío";
        }

        VentaModel venta = new VentaModel();
        venta.setCliente(cliente);
        venta.setFechaVenta(new java.sql.Date(System.currentTimeMillis()));
        List<DetalleVentaModel> detalles = new ArrayList<>();
        double totalVenta = 0;

        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            ProductoModel producto = item.getProducto();
            int cantidadVendida = item.getCantidad();

            if (!productoService.verificarStockDisponible(producto, item.getTalla(), cantidadVendida)) {
                model.addAttribute("error", "Stock insuficiente para el producto " 
                        + producto.getNombre() + " en talla " + item.getTalla());
                model.addAttribute("carrito", carrito);
                return "factura";
            }

            productoService.restarCantidadTalla(producto, item.getTalla(), cantidadVendida);
            productoRepository.save(producto);

            double subtotal = producto.getPrecio() * cantidadVendida;
            totalVenta += subtotal;

            DetalleVentaModel detalle = new DetalleVentaModel();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setTalla(item.getTalla());
            detalle.setCantidad(cantidadVendida);
            detalle.setSubtotal(subtotal);
            detalles.add(detalle);
        }

        venta.setTotal(totalVenta);
        venta.setDetalles(detalles);

        if (cliente.getSaldo() < totalVenta) {
            model.addAttribute("error", "Saldo insuficiente para completar la compra.");
            model.addAttribute("carrito", carrito);
            return "factura";
        }

        cliente.setSaldo(cliente.getSaldo() - totalVenta);
        clientesRepository.save(cliente);
        ventaRepository.save(venta);

        carrito.getCarritoProductos().clear();
        carrito.setCostoCarrito(0);
        carritoRepository.save(carrito);

        model.addAttribute("venta", venta);
        return "facturaCompleta";
    }

    // ------------------- GESTIÓN DE PEDIDOS (ADMIN) -------------------
    @GetMapping("/pedidos")
    @PreAuthorize("hasAnyRole('Administrador','Asesor')")
    public String gestionPedidos(Model model) {
        // Obtener todas las ventas ordenadas por fecha descendente
        List<VentaModel> ventas = ventaRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaVenta"));
        
        // Agregar las ventas al modelo para mostrar en la vista
        model.addAttribute("ventas", ventas);
        
        // Calcular métricas básicas
        long ventasHoy = ventas.stream()
            .filter(v -> {
                java.sql.Date hoy = new java.sql.Date(System.currentTimeMillis());
                return v.getFechaVenta().equals(hoy);
            })
            .count();
        
        double ventasTotal = ventas.stream()
            .mapToDouble(VentaModel::getTotal)
            .sum();
            
        model.addAttribute("ventasHoy", ventasHoy);
        model.addAttribute("ventasTotal", ventasTotal);
        model.addAttribute("totalPedidos", ventas.size());
        
        return "pedidos";
    }

    // ------------------- API PARA CAMBIAR ESTADO DE PEDIDO -------------------
    @PostMapping("/pedidos/cambiar-estado")
    @PreAuthorize("hasAnyRole('Administrador','Asesor')")
    @ResponseBody
    public String cambiarEstadoPedido(@RequestParam Long ventaId, @RequestParam String nuevoEstado) {
        try {
            // Aquí podrías agregar un campo de estado al modelo de VentaModel si es necesario
            // Por ahora solo retornamos éxito
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }
}
