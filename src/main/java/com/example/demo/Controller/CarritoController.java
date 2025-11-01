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
    public String verCarrito(@AuthenticationPrincipal Object user, Model model)
{
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) {
            return "redirect:/login";
        }

        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null) {
            carrito = new CarritoModel();
            carrito.setCliente(cliente);
            carritoRepository.save(carrito);
            cliente.setCarrito(carrito);
            clientesRepository.save(cliente);
        }

        List<CarritoProductoModel> productosEnCarrito = carrito.getCarritoProductos();

        float total = 0;
        for (CarritoProductoModel item : productosEnCarrito) {
            total += item.getProducto().getPrecio() * item.getCantidad();
        }
        carrito.setCostoCarrito(total);

        model.addAttribute("carrito", carrito);
        model.addAttribute("categoriaCalzado", CategoriaEnum.Calzado);
        model.addAttribute("carritoProductos", productosEnCarrito != null ? productosEnCarrito : new ArrayList<>());

        return "carrito";
    }
    

    @PostMapping("/agregarAlCarrito")
    public String agregarAlCarrito(@AuthenticationPrincipal Object user,
                                @RequestParam String nombre,
                                @RequestParam(required = false) TallaEnum talla,
                                @RequestParam(required = false) Integer tallaCalzado,
                                @RequestParam int cantidad,
                                @RequestParam String categoria,
                                RedirectAttributes redirectAttributes) {
        int Stock;
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) return "redirect:/login";
        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null) {
            carrito = new CarritoModel();
            carrito.setCliente(cliente);
            carritoRepository.save(carrito);
            cliente.setCarrito(carrito);
            clientesRepository.save(cliente);
        }
        List<ProductoModel> productos = productoRepository.findByNombre(nombre);
        if (productos.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Producto no encontrado");
            return "redirect:/Menu_Inicio";
        }
        
        ProductoModel producto = productos.get(0);

        //Devuelte la cantdidad disponible segun la categoria y talla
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
                carritoProductoRepository.save(item);
                existe = true;
                break;
            }
        if (!existe) {
            CarritoProductoModel nuevoItem = new CarritoProductoModel(carrito, producto, tallaCalzado, cantidad);
            carrito.getCarritoProductos().add(nuevoItem);
            carritoProductoRepository.save(nuevoItem);
        }

        return "redirect:/carrito";
    }}
    else {  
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
                carritoProductoRepository.save(item);
                existe = true;
                break;
            }
        }
        if (!existe) {
            CarritoProductoModel nuevoItem = new CarritoProductoModel(carrito, producto, talla, cantidad);
            carrito.getCarritoProductos().add(nuevoItem);
            carritoProductoRepository.save(nuevoItem);
        }
        return "redirect:/carrito";
    }
    return "redirect:/carrito";
}





    @PostMapping("/actualizar/{productoId}")
    public String actualizarCantidad(@AuthenticationPrincipal Object user,
                                    @PathVariable Long productoId,
                                    @RequestParam int cantidad,
                                    @RequestParam TallaEnum talla,
                                    RedirectAttributes redirectAttributes) {
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) return "redirect:/login";

        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null) return "redirect:/carrito";

        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            if (item.getProducto().getCodigo().equals(productoId) && item.getTalla() == talla) {
                int stockDisponible = productoService.obtenerCantidadTalla(item.getProducto(), talla);
                if (!productoService.verificarStockDisponible(item.getProducto(), talla, cantidad)) {
                    redirectAttributes.addFlashAttribute("errorMessage", 
                        String.format("La cantidad solicitada excede el stock disponible. Solo quedan %d unidades disponibles en talla %s", 
                            stockDisponible, talla.toString()));
                    return "redirect:/carrito";
                }
                item.setCantidad(cantidad);
                carritoProductoRepository.save(item);
                break;
            }
        }

        return "redirect:/carrito";
    }

    @PostMapping("/eliminarC")
    public String eliminarProductoDelCarrito(@AuthenticationPrincipal Object user,
                                            @RequestParam String nombre,
                                            @RequestParam TallaEnum talla) {
        ClientesModel cliente = authUtils.getCliente(user);
        if (cliente == null) return "redirect:/login";

        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null) return "redirect:/carrito";

        CarritoProductoModel itemEliminar = null;
        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            if (item.getProducto().getNombre().equals(nombre) && item.getTalla() == talla) {
                itemEliminar = item;
                break;
            }
        }

        if (itemEliminar != null) {
            carrito.getCarritoProductos().remove(itemEliminar);
            carritoProductoRepository.delete(itemEliminar); 
            carritoRepository.save(carrito);
        }

        return "redirect:/carrito";
    }
}
