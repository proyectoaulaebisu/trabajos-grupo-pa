package com.example.demo.Service;

import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.ProductoTallaModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Repository.ProductoRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    public Optional<ProductoTallaModel> obtenerProductoTalla(ProductoModel producto, TallaEnum talla) {
        if (producto == null || talla == null) {
            return Optional.empty();
        }
        ProductoModel productoRecargado = productoRepository.findById(producto.getCodigo()).orElse(null);
        if (productoRecargado == null) {
            return Optional.empty();
        }
        return productoRecargado.getTallasCantidades().stream()
                .filter(pt -> pt.getTalla() == talla)
                .findFirst();
    }

    public Optional<ProductoTallaModel> obtenerProductoTalla(ProductoModel producto, int tallaCalzado) {
        if (producto == null) {
            return Optional.empty();
        }
        ProductoModel productoRecargado = productoRepository.findById(producto.getCodigo()).orElse(null);
        if (productoRecargado == null) {
            return Optional.empty();
        }
        return productoRecargado.getTallasCantidades().stream()
                .filter(pt -> pt.getTallaCalzado() == tallaCalzado)
                .findFirst();
    }

    public int obtenerCantidadTalla(ProductoModel producto, TallaEnum talla) {
        return obtenerProductoTalla(producto, talla)
                .map(ProductoTallaModel::getCantidad)
                .orElse(0);
    }

    public int obtenerCantidadTalla(ProductoModel producto, int tallaCalzado) {
        return obtenerProductoTalla(producto, tallaCalzado)
                .map(ProductoTallaModel::getCantidad)
                .orElse(0);
    }

    public void actualizarCantidadTalla(ProductoModel producto, TallaEnum talla, int nuevaCantidad) {
        if (nuevaCantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        obtenerProductoTalla(producto, talla)
                .ifPresent(pt -> {
                    pt.setCantidad(nuevaCantidad);
                    productoRepository.save(producto);
                });
    }

    public void restarCantidadTalla(ProductoModel producto, TallaEnum talla, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a restar debe ser positiva");
        }
        obtenerProductoTalla(producto, talla)
                .ifPresent(pt -> {
                    int nuevaCantidad = pt.getCantidad() - cantidad;
                    if (nuevaCantidad < 0) {
                        throw new IllegalStateException("No hay suficiente stock disponible");
                    }
                    pt.setCantidad(nuevaCantidad);
                    productoRepository.save(producto);
                });
    }

    // --- ESTE ES EL MÉTODO QUE FALTABA ---
    public void restarCantidadTalla(ProductoModel producto, int tallaCalzado, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a restar debe ser positiva");
        }
        obtenerProductoTalla(producto, tallaCalzado)
                .ifPresent(pt -> {
                    int nuevaCantidad = pt.getCantidad() - cantidad;
                    if (nuevaCantidad < 0) {
                        throw new IllegalStateException("No hay suficiente stock disponible");
                    }
                    pt.setCantidad(nuevaCantidad);
                    productoRepository.save(producto);
                });
    }
        public void agregarCantidadTalla(ProductoModel producto, TallaEnum talla, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser positiva");
        }
        obtenerProductoTalla(producto, talla)
                .ifPresent(pt -> {
                    pt.setCantidad(pt.getCantidad() + cantidad);
                    productoRepository.save(producto);
                });
    }

    public void agregarCantidadTalla(ProductoModel producto, int tallaCalzado, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser positiva");
        }
        obtenerProductoTalla(producto, tallaCalzado)
                .ifPresent(pt -> {
                    pt.setCantidad(pt.getCantidad() + cantidad);
                    productoRepository.save(producto);
                });
    }

    public boolean verificarStockDisponible(ProductoModel producto, TallaEnum talla, int cantidadRequerida) {
        if (producto == null || talla == null || cantidadRequerida <= 0) {
            return false;
        }
        return obtenerCantidadTalla(producto, talla) >= cantidadRequerida;
    }

    public boolean verificarStockDisponible(ProductoModel producto, int tallaCalzado, int cantidadRequerida) {
        if (producto == null || cantidadRequerida <= 0) {
            return false;
        }
        return obtenerCantidadTalla(producto, tallaCalzado) >= cantidadRequerida;
    }

    public boolean tieneTallaDisponible(ProductoModel producto, TallaEnum talla) {
        return obtenerCantidadTalla(producto, talla) > 0;
    }
}