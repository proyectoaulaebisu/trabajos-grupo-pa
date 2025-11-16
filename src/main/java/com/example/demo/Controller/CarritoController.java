package com.example.demo.Controller;

import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.CarritoProductoModel;
import com.example.demo.Model.CategoriaEnum;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Repository.CarritoProductoRepository;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Repository.ProductoRepository;
import com.example.demo.Service.ProductoService;

import jakarta.servlet.http.HttpSession;

import com.example.demo.Service.AuthUtils;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CarritoController {

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private CarritoProductoRepository carritoProductoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ClientesRepository clientesRepository;
    
    @Autowired
    private ProductoService productoService;

    @Autowired
    private AuthUtils authUtils;


    @GetMapping("/carrito")
    public String verCarrito(
            @AuthenticationPrincipal Object user,
            HttpSession session,
            Model model) {

        // 1. Detectar si hay cliente logueado
        ClientesModel cliente = authUtils.getCliente(user);

        CarritoModel carrito;
        List<CarritoProductoModel> productosEnCarrito;

        if (cliente != null) {
            
            // 1.1 MIGRAR CARRITO TEMPORAL SI EXISTE (nuevo cliente que acaba de registrarse)
            authUtils.migrarCarritoTemporalACliente(cliente, session);
            
            // RECARGAR cliente para obtener el carrito actualizado
            cliente = clientesRepository.findById(cliente.getId()).orElse(cliente);
            
            carrito = cliente.getCarrito();

            if (carrito == null) {
                carrito = new CarritoModel();
                carrito.setCliente(cliente);
                carritoRepository.save(carrito);

                cliente.setCarrito(carrito);
                clientesRepository.save(cliente);
            } else {
                // RECARGAR el carrito desde la BD para obtener los productos actualizados
                carrito = carritoRepository.findById(carrito.getId()).orElse(carrito);
            }

            productosEnCarrito = carrito.getCarritoProductos();
        } else {
            
            carrito = (CarritoModel) session.getAttribute("carritoTemporal");

            if (carrito == null) {
                carrito = new CarritoModel();
                carrito.setCarritoProductos(new ArrayList<>());
                session.setAttribute("carritoTemporal", carrito);
            }

            productosEnCarrito = carrito.getCarritoProductos();
        }

        // Calcular total
        float total = 0;
        if (productosEnCarrito != null) {
            for (CarritoProductoModel item : productosEnCarrito) {
                total += item.getProducto().getPrecio() * item.getCantidad();
            }
        }
        carrito.setCostoCarrito(total);

        // Agregar datos al modelo
        model.addAttribute("carrito", carrito);
        model.addAttribute("carritoProductos", productosEnCarrito != null ? productosEnCarrito : new ArrayList<>());
        model.addAttribute("categoriaCalzado", CategoriaEnum.Calzado);

        return "carrito";
    }
    

    @PostMapping("/agregarAlCarrito")
    public String agregarAlCarrito(@AuthenticationPrincipal Object user,
                                @RequestParam String nombre,
                                @RequestParam(required = false) TallaEnum talla,
                                @RequestParam(required = false) Integer tallaCalzado,
                                @RequestParam int cantidad,
                                @RequestParam String categoria,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {

        int Stock;
        ClientesModel cliente = authUtils.getCliente(user);
        boolean esCliente = cliente != null; // Flag para saber si es cliente logueado

        CarritoModel carrito;

        // Obtener o crear el carrito según si está logueado o no
        if (esCliente && cliente != null) {
            // CLIENTE LOGUEADO → usar carrito de BD
            carrito = cliente.getCarrito();
            if (carrito == null) {
                carrito = new CarritoModel();
                carrito.setCliente(cliente);
                carritoRepository.save(carrito);
                cliente.setCarrito(carrito);
                clientesRepository.save(cliente);
            }
        } else {
            // USUARIO ANÓNIMO → usar carrito temporal en sesión
            carrito = (CarritoModel) session.getAttribute("carritoTemporal");
            if (carrito == null) {
                carrito = new CarritoModel();
                carrito.setCarritoProductos(new ArrayList<>());
                session.setAttribute("carritoTemporal", carrito);
            }
        }

        // Validar que el producto existe
        List<ProductoModel> productos = productoRepository.findByNombre(nombre);
        if (productos.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Producto no encontrado");
            return "redirect:/Menu_Inicio";
        }
        
        ProductoModel producto = productos.get(0);

        // Validar stock según categoría
        if(categoria.equals("Calzado")) {
            int stockDisponible = productoService.obtenerCantidadTalla(producto, tallaCalzado);
            if (!productoService.verificarStockDisponible(producto, tallaCalzado, cantidad)) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    String.format("Stock insuficiente. Solo quedan %d unidades disponibles en talla %d", 
                        stockDisponible, tallaCalzado));
                return "redirect:/Menu_Inicio";
            }
            Stock = stockDisponible;
        } else {
            int stockDisponible = productoService.obtenerCantidadTalla(producto, talla);
            if (!productoService.verificarStockDisponible(producto, talla, cantidad)) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    String.format("Stock insuficiente. Solo quedan %d unidades disponibles en talla %s", 
                        stockDisponible, talla.toString()));
                return "redirect:/Menu_Inicio";
            }
            Stock = stockDisponible;
        }
        
        // Agregar producto al carrito
        if(categoria.equals("Calzado")) {
            boolean existe = false;
            for (CarritoProductoModel item : carrito.getCarritoProductos()) {
                if (item.getProducto().getNombre().equals(nombre) && item.getTallaCalzado() == tallaCalzado) {
                    int nuevaCantidad = item.getCantidad() + cantidad;

                    if (!productoService.verificarStockDisponible(producto, tallaCalzado, nuevaCantidad)) {
                        redirectAttributes.addFlashAttribute("errorMessage", 
                            String.format("No se puede agregar más unidades. Solo quedan %d unidades disponibles en talla %d", 
                                Stock, tallaCalzado));
                        return "redirect:/carrito";
                    }

                    item.setCantidad(nuevaCantidad);
                    if (esCliente) {
                        carritoProductoRepository.save(item);
                    }
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                CarritoProductoModel nuevoItem = new CarritoProductoModel(carrito, producto, tallaCalzado, cantidad);
                carrito.getCarritoProductos().add(nuevoItem);
                if (esCliente) {
                    carritoProductoRepository.save(nuevoItem);
                }
            }
        } else {  
            boolean existe = false;
            for (CarritoProductoModel item : carrito.getCarritoProductos()) {
                if (item.getProducto().getNombre().equals(nombre) && item.getTalla() == talla) {
                    int nuevaCantidad = item.getCantidad() + cantidad;

                    if (!productoService.verificarStockDisponible(producto, talla, nuevaCantidad)) {
                        redirectAttributes.addFlashAttribute("errorMessage", 
                            String.format("No se puede agregar más unidades. Solo quedan %d unidades disponibles en talla %s", 
                                Stock, talla.toString()));
                        return "redirect:/carrito";
                    }

                    item.setCantidad(nuevaCantidad);
                    if (esCliente) {
                        carritoProductoRepository.save(item);
                    }
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                CarritoProductoModel nuevoItem = new CarritoProductoModel(carrito, producto, talla, cantidad);
                carrito.getCarritoProductos().add(nuevoItem);
                if (esCliente) {
                    carritoProductoRepository.save(nuevoItem);
                }
            }
        }
        
        // Actualizar sesión si es temporal
        if (!esCliente) {
            session.setAttribute("carritoTemporal", carrito);
        }
        
        return "redirect:/carrito";
    }

    @PostMapping("/actualizar/{productoId}")
    public String actualizarCantidad(@AuthenticationPrincipal Object user,
                                    @PathVariable Long productoId,
                                    @RequestParam int cantidad,
                                    @RequestParam TallaEnum talla,
                                    @RequestParam(required = false) Integer tallaCalzado,
                                    RedirectAttributes redirectAttributes,
                                    HttpSession session) {
        ClientesModel cliente = authUtils.getCliente(user);
        boolean esCliente = cliente != null;

        CarritoModel carrito;
        
        if (esCliente && cliente != null) {
            // CLIENTE LOGUEADO → usar carrito de BD
            carrito = cliente.getCarrito();
            if (carrito == null) return "redirect:/carrito";
        } else {
            // USUARIO ANÓNIMO → usar carrito temporal
            carrito = (CarritoModel) session.getAttribute("carritoTemporal");
            if (carrito == null) return "redirect:/carrito";
        }

        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            boolean coincide = false;
            
            // Verificar si es calzado o ropa
            if (tallaCalzado != null) {
                coincide = item.getProducto().getCodigo().equals(productoId) && item.getTallaCalzado() == tallaCalzado;
            } else {
                coincide = item.getProducto().getCodigo().equals(productoId) && item.getTalla() == talla;
            }
            
            if (coincide) {
                ProductoModel producto = item.getProducto();
                int stockDisponible;
                
                if (tallaCalzado != null) {
                    stockDisponible = productoService.obtenerCantidadTalla(producto, tallaCalzado);
                    if (!productoService.verificarStockDisponible(producto, tallaCalzado, cantidad)) {
                        redirectAttributes.addFlashAttribute("errorMessage", 
                            String.format("La cantidad solicitada excede el stock disponible. Solo quedan %d unidades disponibles en talla %d", 
                                stockDisponible, tallaCalzado));
                        return "redirect:/carrito";
                    }
                } else {
                    stockDisponible = productoService.obtenerCantidadTalla(producto, talla);
                    if (!productoService.verificarStockDisponible(producto, talla, cantidad)) {
                        redirectAttributes.addFlashAttribute("errorMessage", 
                            String.format("La cantidad solicitada excede el stock disponible. Solo quedan %d unidades disponibles en talla %s", 
                                stockDisponible, talla.toString()));
                        return "redirect:/carrito";
                    }
                }
                
                item.setCantidad(cantidad);
                
                // Solo guardar si es cliente logueado
                if (esCliente) {
                    carritoProductoRepository.save(item);
                }
                break;
            }
        }

        // Actualizar sesión si es temporal
        if (!esCliente) {
            session.setAttribute("carritoTemporal", carrito);
        }

        return "redirect:/carrito";
    }

    @PostMapping("/eliminarC")
    public String eliminarProductoDelCarrito(@AuthenticationPrincipal Object user,
                                            @RequestParam String nombre,
                                            @RequestParam(required = false) TallaEnum talla,
                                            @RequestParam(required = false) Integer tallaCalzado,
                                            HttpSession session) {
        ClientesModel cliente = authUtils.getCliente(user);
        boolean esCliente = cliente != null;

        CarritoModel carrito;
        
        if (esCliente && cliente != null) {
            // CLIENTE LOGUEADO → usar carrito de BD
            carrito = cliente.getCarrito();
            if (carrito == null) return "redirect:/carrito";
        } else {
            // USUARIO ANÓNIMO → usar carrito temporal
            carrito = (CarritoModel) session.getAttribute("carritoTemporal");
            if (carrito == null) return "redirect:/carrito";
        }

        CarritoProductoModel itemEliminar = null;
        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            boolean coincide = false;
            
            // Verificar si es calzado o ropa
            if (tallaCalzado != null) {
                coincide = item.getProducto().getNombre().equals(nombre) && item.getTallaCalzado() == tallaCalzado;
            } else {
                coincide = item.getProducto().getNombre().equals(nombre) && item.getTalla() == talla;
            }
            
            if (coincide) {
                itemEliminar = item;
                break;
            }
        }

        if (itemEliminar != null) {
            carrito.getCarritoProductos().remove(itemEliminar);
            
            // Solo eliminar de BD si es cliente logueado
            if (esCliente) {
                carritoProductoRepository.delete(itemEliminar);
                carritoRepository.save(carrito);
            } else {
                // Actualizar sesión si es temporal
                session.setAttribute("carritoTemporal", carrito);
            }
        }

        return "redirect:/carrito";
    }
}
