package com.example.demo.Service;

import com.example.demo.Model.*;
import com.example.demo.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    
    @Autowired
    private ClientesRepository clientesRepository;

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CarritoProductoRepository carritoProductoRepository;


    // ------------------- PROCESAR VENTA -------------------
    @Transactional
    public VentaModel procesarNuevaVenta(ClientesModel cliente, double costoEnvio) {
        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null || carrito.getCarritoProductos().isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío para el cliente: " + cliente.getEmail());
        }

        VentaModel venta = new VentaModel();
        venta.setCliente(cliente);
        
        // Generar número de guía único
        String numeroGuia = "EBISU-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) 
                          + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        venta.setNumeroGuia(numeroGuia);
        
        double totalVenta = 0;

        // Primero, verificar stock para todos los productos antes de modificar cualquier cosa
        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            ProductoModel producto = item.getProducto();
            int cantidadVendida = item.getCantidad();
            
            // --- INICIO DE LA CORRECCIÓN ---
            boolean stockSuficiente;
            String tallaMostrada;

            if (item.getTalla() != TallaEnum.Na) { // Es un producto de ropa
                stockSuficiente = productoService.verificarStockDisponible(producto, item.getTalla(), cantidadVendida);
                tallaMostrada = item.getTalla().name();
            } else { // Es un producto de calzado
                stockSuficiente = productoService.verificarStockDisponible(producto, item.getTallaCalzado(), cantidadVendida);
                tallaMostrada = String.valueOf(item.getTallaCalzado());
            }

            if (!stockSuficiente) {
                throw new IllegalStateException("Stock insuficiente para el producto " 
                        + producto.getNombre() + " en talla " + tallaMostrada);
            }
            // --- FIN DE LA CORRECCIÓN ---
        }

        // Si el stock es suficiente, procedemos con la creación de detalles y actualización de stock/saldo
        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            ProductoModel producto = item.getProducto();
            int cantidadVendida = item.getCantidad();

            // --- INICIO DE LA CORRECCIÓN ---
            // Restar la cantidad del stock (usando el método correcto)
            if (item.getTalla() != TallaEnum.Na) { // Es un producto de ropa
                productoService.restarCantidadTalla(producto, item.getTalla(), cantidadVendida);
            } else { // Es un producto de calzado
                productoService.restarCantidadTalla(producto, item.getTallaCalzado(), cantidadVendida);
            }
            // --- FIN DE LA CORRECCIÓN ---

            double subtotal = producto.getPrecio() * cantidadVendida;
            totalVenta += subtotal;

            DetalleVentaModel detalle = new DetalleVentaModel();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setTalla(item.getTalla());
            detalle.setTallaCalzado(item.getTallaCalzado());
            detalle.setCantidad(cantidadVendida);
            detalle.setSubtotal(subtotal);
            venta.getDetalles().add(detalle);
        }

        // Agregar costo de envío al total
        totalVenta += costoEnvio;
        venta.setTotal(totalVenta);

        if (cliente.getSaldo() < totalVenta) {
            throw new IllegalStateException("Saldo insuficiente para completar la compra.");
        }
        cliente.setSaldo(cliente.getSaldo() - totalVenta);
        clientesRepository.save(cliente);

        ventaRepository.save(venta);

        carritoProductoRepository.deleteAll(carrito.getCarritoProductos());
        carrito.getCarritoProductos().clear();
        carrito.setCostoCarrito(0.0f);
        carritoRepository.save(carrito);

        return venta;
    }

    // Método sobrecargado para mantener compatibilidad hacia atrás (sin costo de envío)
    public VentaModel procesarNuevaVenta(ClientesModel cliente) {
        return procesarNuevaVenta(cliente, 0.0);
    }

    @Transactional
    public VentaModel cancelarVentaCliente(Long ventaId, ClientesModel cliente) {
        // 1. Encontrar el pedido y validar que existe
        VentaModel venta = ventaRepository.findById(ventaId)
                                         .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + ventaId));

        // 2. Seguridad: Validar que el pedido pertenece al cliente que lo solicita
        if (!venta.getCliente().getId().equals(cliente.getId())) {
            throw new IllegalStateException("Acceso denegado. Este pedido no le pertenece.");
        }

        // 3. Regla de negocio: Solo se pueden cancelar pedidos en estado PENDIENTE o CONFIRMADO
        if (venta.getEstado() != EstadoVentaEnum.PENDIENTE && venta.getEstado() != EstadoVentaEnum.CONFIRMADO) {
            throw new IllegalStateException("No se puede cancelar el pedido porque ya ha sido procesado o enviado.");
        }

        // 4. Devolver el saldo al cliente
        double totalVenta = venta.getTotal();
        cliente.setSaldo(cliente.getSaldo() + totalVenta);
        clientesRepository.save(cliente);

        // 5. Devolver los productos al stock
        for (DetalleVentaModel detalle : venta.getDetalles()) {
            if (detalle.getTalla() != TallaEnum.Na) { // Es ropa
                productoService.agregarCantidadTalla(detalle.getProducto(), detalle.getTalla(), detalle.getCantidad());
            } else { // Es calzado
                productoService.agregarCantidadTalla(detalle.getProducto(), detalle.getTallaCalzado(), detalle.getCantidad());
            }
        }

        // 6. Actualizar el estado del pedido a CANCELADO
        venta.setEstado(EstadoVentaEnum.CANCELADO);
        return ventaRepository.save(venta);
    }

    // ------------------- GESTIÓN DE ESTADOS Y FECHAS (ADMIN) -------------------

    public Optional<VentaModel> getVentaById(Long ventaId) {
        return ventaRepository.findById(ventaId);
    }

    @Transactional
    public VentaModel actualizarEstadoVenta(Long ventaId, EstadoVentaEnum nuevoEstado, LocalDateTime fecha) {
        VentaModel venta = ventaRepository.findById(ventaId)
                                         .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada con ID: " + ventaId));

        if (venta.getEstado() == EstadoVentaEnum.ENTREGADO && nuevoEstado != EstadoVentaEnum.DEVUELTO) {
            throw new IllegalStateException("No se puede cambiar el estado de un pedido entregado a otro que no sea devuelto.");
        }

        venta.setEstado(nuevoEstado);

        if (nuevoEstado == EstadoVentaEnum.ENVIADO && venta.getFechaEnvio() == null) {
            venta.setFechaEnvio(fecha != null ? fecha : LocalDateTime.now());
        }
        if (nuevoEstado == EstadoVentaEnum.ENTREGADO && venta.getFechaEntregaReal() == null) {
            venta.setFechaEntregaReal(fecha != null ? fecha : LocalDateTime.now());
        }

        return ventaRepository.save(venta);
    }

    @Transactional
    public VentaModel establecerFechaEntregaEstimada(Long ventaId, LocalDateTime fechaEstimada) {
        VentaModel venta = ventaRepository.findById(ventaId)
                                         .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada con ID: " + ventaId));
        venta.setFechaEntregaEstimada(fechaEstimada);
        return ventaRepository.save(venta);
    }

    public List<VentaModel> getTodasLasVentasOrdenadasDesc() {
        return ventaRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "fechaCreacion"));
    }

    public List<VentaModel> getVentasByCliente(ClientesModel cliente) {
        return ventaRepository.findByCliente(cliente);
    }

    public Optional<VentaModel> obtenerVentaPorId(Long ventaId) {
        return ventaRepository.findById(ventaId);
    }
}