package com.example.demo.Controller;

import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.CarritoProductoModel;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Model.UsuarioModel;
import com.example.demo.Repository.CarritoProductoRepository;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Repository.ProductoRepository;
import com.example.demo.Service.ProductoService;

import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CarritoController extends SessionController {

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

    @GetMapping("/carrito")
    public String verCarrito(HttpSession session, Model model) {
        ClientesModel cliente = (ClientesModel) session.getAttribute("clienteLogueado");
        UsuarioModel usuario = (UsuarioModel) session.getAttribute("usuarioLogueado");

        if (cliente == null && usuario == null) {
            return "redirect:/login";
        }

        model.addAttribute("cliente", cliente);
        model.addAttribute("usuarioLogueado", usuario);

            agregarSesion( session, model);
            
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
        model.addAttribute("carritoProductos", productosEnCarrito != null ? productosEnCarrito : new ArrayList<>());

        return "carrito";
    }

    @PostMapping("/agregarAlCarrito")
    public String agregarAlCarrito(@RequestParam String nombre,
            @RequestParam TallaEnum talla,
            @RequestParam int cantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        ClientesModel cliente = (ClientesModel) session.getAttribute("clienteLogueado");

        if (cliente == null) {
            return "redirect:/login";
        }

        // Buscar el producto por nombre
        List<ProductoModel> productos = productoRepository.findByNombre(nombre);
        if (productos.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Producto no encontrado");
            return "redirect:/Menu_Inicio";
        }
        
        ProductoModel producto = productos.get(0); // Tomamos el primer producto que coincida con el nombre
        
        // Verificar si hay stock disponible para la talla seleccionada
        int stockDisponible = productoService.obtenerCantidadTalla(producto, talla);
        if (!productoService.verificarStockDisponible(producto, talla, cantidad)) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                String.format("Stock insuficiente. Solo quedan %d unidades disponibles en talla %s", 
                    stockDisponible, talla.toString()));
            redirectAttributes.addFlashAttribute("stockDisponible", stockDisponible);
            return "redirect:/Menu_Inicio";
        }

        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null) {
            carrito = new CarritoModel();
            carrito.setCliente(cliente);
            carritoRepository.save(carrito);
            cliente.setCarrito(carrito);
            clientesRepository.save(cliente);
        }

        boolean existe = false;
        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            if (item.getProducto().getNombre().equals(nombre) && item.getTalla() == talla) {
                int nuevaCantidad = item.getCantidad() + cantidad;

                if (!productoService.verificarStockDisponible(producto, talla, nuevaCantidad)) {
                    redirectAttributes.addFlashAttribute("errorMessage", 
                        String.format("No se puede agregar más unidades. Solo quedan %d unidades disponibles en talla %s", 
                            stockDisponible, talla.toString()));
                    redirectAttributes.addFlashAttribute("stockDisponible", stockDisponible);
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

    @PostMapping("/actualizar/{productoId}")
    public String actualizarCantidad(@PathVariable Long productoId,
            @RequestParam int cantidad,
            @RequestParam TallaEnum talla,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        ClientesModel cliente = (ClientesModel) session.getAttribute("clienteLogueado");
        if (cliente == null)
            return "redirect:/login";

        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null)
            return "redirect:/carrito";

        for (CarritoProductoModel item : carrito.getCarritoProductos()) {
            if (item.getProducto().getCodigo().equals(productoId) && item.getTalla() == talla) {
                int stockDisponible = productoService.obtenerCantidadTalla(item.getProducto(), talla);
                if (!productoService.verificarStockDisponible(item.getProducto(), talla, cantidad)) {
                    redirectAttributes.addFlashAttribute("errorMessage", 
                        String.format("La cantidad solicitada excede el stock disponible. Solo quedan %d unidades disponibles en talla %s", 
                            stockDisponible, talla.toString()));
                    redirectAttributes.addFlashAttribute("stockDisponible", stockDisponible);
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
    public String eliminarProductoDelCarrito(@RequestParam String nombre,
            @RequestParam TallaEnum talla,
            HttpSession session) {
        ClientesModel cliente = (ClientesModel) session.getAttribute("clienteLogueado");
        if (cliente == null)
            return "redirect:/login";

        CarritoModel carrito = cliente.getCarrito();
        if (carrito == null)
            return "redirect:/carrito";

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
