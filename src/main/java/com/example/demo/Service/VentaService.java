package com.example.demo.Service;

import com.example.demo.Model.*;
import com.example.demo.Repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class VentaService {

    private static final Logger logger = LoggerFactory.getLogger(VentaService.class);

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

    @Transactional
    public VentaModel procesarNuevaVenta(ClientesModel cliente, double costoEnvio) {
        logger.info("Iniciando procesamiento de venta para cliente: {}", cliente.getEmail());
        
        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null || carrito.getCarritoProductos().isEmpty()) {
            logger.warn("Intento de venta con carrito vacío para cliente: {}", cliente.getEmail());
            throw new IllegalArgumentException("El carrito está vacío para el cliente: " + cliente.getEmail());
        }

        VentaModel venta = new VentaModel();
        venta.setCliente(cliente);
        
        String numeroGuia = "EBISU-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) 
                          + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        venta.setNumeroGuia(numeroGuia);
        logger.debug("Número de guía generado: {}", numeroGuia);
        
        double totalVenta = 0;

        // Verificar stock de todos los items
        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            ProductoModel producto = item.getProducto();
            int cantidadVendida = item.getCantidad();
            
            boolean stockSuficiente;
            String tallaMostrada;

            if (item.getTalla() != TallaEnum.Na) {
                stockSuficiente = productoService.verificarStockDisponible(producto, item.getTalla(), cantidadVendida);
                tallaMostrada = item.getTalla().name();
            } else {
                stockSuficiente = productoService.verificarStockDisponible(producto, item.getTallaCalzado(), cantidadVendida);
                tallaMostrada = String.valueOf(item.getTallaCalzado());
            }

            if (!stockSuficiente) {
                logger.error("Stock insuficiente para producto: {} en talla: {}", producto.getNombre(), tallaMostrada);
                throw new IllegalStateException("Stock insuficiente para el producto " 
                        + producto.getNombre() + " en talla " + tallaMostrada);
            }
        }

        // Procesar items del carrito
        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            ProductoModel producto = item.getProducto();
            int cantidadVendida = item.getCantidad();

            if (item.getTalla() != TallaEnum.Na) {
                productoService.restarCantidadTalla(producto, item.getTalla(), cantidadVendida);
            } else {
                productoService.restarCantidadTalla(producto, item.getTallaCalzado(), cantidadVendida);
            }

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
            
            logger.debug("Item agregado a venta: {} x{} = ${}", producto.getNombre(), cantidadVendida, subtotal);
        }

        // Agregar costo de envío al total
        totalVenta += costoEnvio;
        venta.setTotal(totalVenta);
        logger.info("Total de venta calculado: ${} (envío: ${})", totalVenta, costoEnvio);

        // Validar saldo
        if (cliente.getSaldo() < totalVenta) {
            logger.warn("Saldo insuficiente para cliente: {} (necesita: ${}, tiene: ${})", 
                cliente.getEmail(), totalVenta, cliente.getSaldo());
            throw new IllegalStateException("Saldo insuficiente para completar la compra.");
        }
        
        cliente.setSaldo(cliente.getSaldo() - totalVenta);
        clientesRepository.save(cliente);

        ventaRepository.save(venta);
        logger.info("Venta guardada exitosamente. ID: {}, Número Guía: {}", venta.getVentaId(), numeroGuia);

        carritoProductoRepository.deleteAll(carrito.getCarritoProductos());
        carrito.getCarritoProductos().clear();
        carrito.setCostoCarrito(0.0f);
        carritoRepository.save(carrito);

        logger.info("Carrito limpiado para cliente: {}", cliente.getEmail());
        return venta;
    }

    // Método sobrecargado para mantener compatibilidad hacia atrás (sin costo de envío)
    public VentaModel procesarNuevaVenta(ClientesModel cliente) {
        return procesarNuevaVenta(cliente, 0.0);
    }

    @Transactional
    public VentaModel cancelarVentaCliente(Long ventaId, ClientesModel cliente) {
        logger.info("Iniciando cancelación de venta. ID: {}, Cliente: {}", ventaId, cliente.getEmail());
        
        VentaModel venta = ventaRepository.findById(ventaId)
                                         .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + ventaId));

        if (!venta.getCliente().getId().equals(cliente.getId())) {
            logger.warn("Intento de cancelación no autorizada. Venta: {}, Cliente solicitante: {}", 
                ventaId, cliente.getEmail());
            throw new IllegalStateException("Acceso denegado. Este pedido no le pertenece.");
        }

        if (venta.getEstado() != EstadoVentaEnum.PENDIENTE && venta.getEstado() != EstadoVentaEnum.CONFIRMADO) {
            logger.warn("Intento de cancelar venta en estado no cancelable: {} con estado: {}", 
                ventaId, venta.getEstado());
            throw new IllegalStateException("No se puede cancelar el pedido porque ya ha sido procesado o enviado.");
        }

        double totalVenta = venta.getTotal();
        cliente.setSaldo(cliente.getSaldo() + totalVenta);
        clientesRepository.save(cliente);

        for (DetalleVentaModel detalle : venta.getDetalles()) {
            if (detalle.getTalla() != TallaEnum.Na) {
                productoService.agregarCantidadTalla(detalle.getProducto(), detalle.getTalla(), detalle.getCantidad());
            } else {
                productoService.agregarCantidadTalla(detalle.getProducto(), detalle.getTallaCalzado(), detalle.getCantidad());
            }
        }

        venta.setEstado(EstadoVentaEnum.CANCELADO);
        ventaRepository.save(venta);
        logger.info("Venta cancelada exitosamente. ID: {}, Reembolso: ${}", ventaId, totalVenta);
        
        return venta;
    }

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

    // OPTIMIZACIÓN: Retorna página en lugar de TODOS los registros
    public Page<VentaModel> getTodasLasVentasPaginadas(Pageable pageable) {
        return ventaRepository.findAll(pageable);
    }

    // Mantener para compatibilidad hacia atrás (aunque NO se debe usar)
    @Deprecated
    public List<VentaModel> getTodasLasVentasOrdenadasDesc() {
        // ADVERTENCIA: Este método carga TODOS los registros. Usar getTodasLasVentasPaginadas en su lugar
        return ventaRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "fechaCreacion"));
    }

    // OPTIMIZACIÓN: Contar ventas de hoy usando query en BD
    public long contarVentasHoy() {
        return ventaRepository.countVentasHoy();
    }
    
    // OPTIMIZACIÓN: Contar ventas por estado(s) usando query en BD
    public long contarVentasPorEstado(EstadoVentaEnum... estados) {
        long total = 0;
        for (EstadoVentaEnum estado : estados) {
            total += ventaRepository.countByEstado(estado);
        }
        return total;
    }
    
    // OPTIMIZACIÓN: Sumar total de todas las ventas en BD
    public double sumarTotalVentas() {
        return ventaRepository.sumAllVentas();
    }

    public List<VentaModel> getVentasByCliente(ClientesModel cliente) {
        return ventaRepository.findByCliente(cliente);
    }

    public Optional<VentaModel> obtenerVentaPorId(Long ventaId) {
        return ventaRepository.findById(ventaId);
    }
}