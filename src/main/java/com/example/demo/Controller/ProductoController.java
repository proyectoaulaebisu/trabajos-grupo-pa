package com.example.demo.Controller;

import com.example.demo.DTO.ProductoFormDTO;
import com.example.demo.Model.CalzadoTallaEnum;
import com.example.demo.Model.CategoriaEnum;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.ProductoTallaModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Repository.ProductoRepository;
import com.example.demo.Repository.CarritoProductoRepository;
import com.example.demo.Service.FileStorageService;
import com.example.demo.Service.ValidationService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class ProductoController {

    private static final Logger logger = LoggerFactory.getLogger(ProductoController.class);

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CarritoProductoRepository carritoProductoRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private ValidationService validationService;

    // ------------------- FORMULARIO Y LISTADO -------------------
    @GetMapping("/formularioRopa")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String mostrarFormularioYListado(
            @RequestParam(required = false) Long codigo,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            Model model) {

        if (codigo != null) {
            ProductoModel producto = productoRepository.findById(codigo).orElse(new ProductoModel());
            ProductoFormDTO productoForm = convertirADTO(producto);
            model.addAttribute("producto", productoForm);
        } else {
            model.addAttribute("producto", new ProductoFormDTO());
        }

        // OPTIMIZACIÓN: Usar paginación en lugar de cargar TODOS los productos
        Page<ProductoModel> productosPage = productoRepository.findAll(PageRequest.of(page, size));
        model.addAttribute("productos", productosPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productosPage.getTotalPages());
        model.addAttribute("totalItems", productosPage.getTotalElements());
        
        model.addAttribute("tallas", TallaEnum.values());
        model.addAttribute("categorias", CategoriaEnum.values());
        model.addAttribute("tallasCalzado", CalzadoTallaEnum.values());
        model.addAttribute("categoriaCalzado", CategoriaEnum.Calzado);
        model.addAttribute("calzadoVacio", CalzadoTallaEnum.Na);
        model.addAttribute("tallaVacia", TallaEnum.Na);
        return "formularioRopa";
    }

    // ------------------- AGREGAR PRODUCTO -------------------
    @PostMapping("/agregar")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String agregarProducto(@ModelAttribute ProductoFormDTO productoForm,
                                @RequestParam("imagen") MultipartFile file,
                                RedirectAttributes redirectAttributes) {
        try {
            logger.info("Iniciando creación de nuevo producto: {}", productoForm.getNombre());
            
            // Validar formulario
            validationService.validateProductoForm(productoForm);
            
            // Validar imagen
            if (file == null || file.isEmpty()) {
                logger.warn("Intento de crear producto sin imagen");
                throw new IllegalArgumentException("La imagen del producto es requerida");
            }

            ProductoModel producto = new ProductoModel();
            producto.setNombre(productoForm.getNombre());
            producto.setPrecio(productoForm.getPrecio());
            producto.setCategoria(CategoriaEnum.valueOf(productoForm.getCategoria()));

            // Guardar imagen con validación de seguridad
            String imagenUrl = fileStorageService.saveFile(file);
            producto.setImagenUrl(imagenUrl);

            producto.setTallasCantidades(new HashSet<>());

            if(producto.getCategoria() == CategoriaEnum.Calzado) {
                for (Map.Entry<String, Integer> entry : productoForm.getTallasCantidades().entrySet()) {
                if (entry.getValue() > 0) {
                    CalzadoTallaEnum CalzadoTalla = CalzadoTallaEnum.valueOf(entry.getKey());
                    ProductoTallaModel productoTalla = new ProductoTallaModel(producto, CalzadoTalla.getTalla(), entry.getValue());
                    producto.getTallasCantidades().add(productoTalla);
                }
            }
            } else{
            for (Map.Entry<String, Integer> entry : productoForm.getTallasCantidades().entrySet()) {
                if (entry.getValue() > 0) {
                    TallaEnum talla = TallaEnum.valueOf(entry.getKey());
                    ProductoTallaModel productoTalla = new ProductoTallaModel(producto, talla, entry.getValue());
                    producto.getTallasCantidades().add(productoTalla);
                }
            }
            }

            productoRepository.save(producto);
            logger.info("Producto creado exitosamente: {} (ID: {})", producto.getNombre(), producto.getCodigo());
            redirectAttributes.addFlashAttribute("successMessage", "Producto creado exitosamente");
            return "redirect:/formularioRopa";
        } catch (IllegalArgumentException e) {
            logger.warn("Error en validación: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/formularioRopa";
        } catch (Exception e) {
            logger.error("Error al crear producto: ", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error al guardar el producto: " + e.getMessage());
            return "redirect:/formularioRopa";
        }
    }

    // ------------------- EDITAR PRODUCTO -------------------
    @PostMapping("/editar")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String editarRopa(@ModelAttribute ProductoFormDTO productoForm,
                            @RequestParam(value = "imagen", required = false) MultipartFile file,
                            RedirectAttributes redirectAttributes) {
        try {
            logger.info("Iniciando edición de producto: ID {}", productoForm.getCodigo());
            
            validationService.validateProductoForm(productoForm);

            ProductoModel producto = productoRepository.findById(productoForm.getCodigo())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

            producto.setNombre(productoForm.getNombre());
            producto.setPrecio(productoForm.getPrecio());
            producto.setCategoria(CategoriaEnum.valueOf(productoForm.getCategoria()));

            if (file != null && !file.isEmpty()) {
                String imagenUrl = fileStorageService.saveFile(file);
                producto.setImagenUrl(imagenUrl);
            }
            producto.getTallasCantidades().clear();
            
            if(producto.getCategoria() == CategoriaEnum.Calzado) {
                for (Map.Entry<String, Integer> entry : productoForm.getTallasCantidades().entrySet()) {
                if (entry.getValue() > 0) {
                    CalzadoTallaEnum CalzadoTalla = CalzadoTallaEnum.valueOf(entry.getKey());
                    ProductoTallaModel productoTalla = new ProductoTallaModel(producto, CalzadoTalla.getTalla(), entry.getValue());
                    producto.getTallasCantidades().add(productoTalla);
                }
            }
            } else{
            for (Map.Entry<String, Integer> entry : productoForm.getTallasCantidades().entrySet()) {
                if (entry.getValue() > 0) {
                    TallaEnum talla = TallaEnum.valueOf(entry.getKey());
                    ProductoTallaModel productoTalla = new ProductoTallaModel(producto, talla, entry.getValue());
                    producto.getTallasCantidades().add(productoTalla);
                }
            }
            }

            productoRepository.save(producto);
            return "redirect:/formularioRopa";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/formularioRopa?error=Error+al+actualizar+el+producto";
        }
    }

    // ------------------- ELIMINAR PRODUCTO -------------------
    @PostMapping("/eliminar/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // Validar que el producto existe
            ProductoModel producto = productoRepository.findById(id)
                    .orElse(null);
            
            if (producto == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "❌ Producto no encontrado");
                return "redirect:/formularioRopa";
            }

            String nombreProducto = producto.getNombre();

            // 1. Eliminar todos los CarritoProducto que referencian este producto
            carritoProductoRepository.deleteByProductoCodigo(id);

            // 2. Eliminar el producto (las ProductoTallaModel se eliminarán en cascada)
            productoRepository.deleteById(id);

            redirectAttributes.addFlashAttribute("successMessage", 
                "✅ Producto '" + nombreProducto + "' eliminado correctamente");

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", 
                "❌ Error al eliminar el producto. Puede estar vinculado a órdenes existentes.");
        }
        return "redirect:/formularioRopa";
    }

    // ------------------- ACTIVAR / DESACTIVAR PRODUCTO -------------------
    @PostMapping("/toggle-activo/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String toggleActivo(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ProductoModel producto = productoRepository.findById(id).orElse(null);
            if (producto == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "❌ Producto no encontrado");
                return "redirect:/formularioRopa";
            }
            
            // Si es null, lo tratamos como Activo (true) por defecto.
            boolean estadoActual = producto.getActivo() == null || producto.getActivo();
            producto.setActivo(!estadoActual);
            productoRepository.save(producto);
            
            String estadoStr = producto.getActivo() ? "activado" : "desactivado";
            redirectAttributes.addFlashAttribute("successMessage", 
                "✅ Producto '" + producto.getNombre() + "' " + estadoStr + " correctamente");
                
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", 
                "❌ Error al cambiar el estado del producto.");
        }
        return "redirect:/formularioRopa";
    }

    // ------------------- REPONER STOCK -------------------
    @GetMapping("/reponer")
    @PreAuthorize("hasRole('Administrador') or hasRole('Asesor')")
    public String mostrarProductosBajos(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        PageRequest pageable = PageRequest.of(page, 12, Sort.by("codigo").descending());
        Page<ProductoModel> productosBajosPage = productoRepository.findProductosConStockBajo(pageable);
        
        model.addAttribute("productosPage", productosBajosPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productosBajosPage.getTotalPages());
        model.addAttribute("calzado", CategoriaEnum.Calzado);
        return "reponer";
    }

    @PostMapping("/reponer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String reponerStock(@RequestParam("id") Long id,
                            @RequestParam("talla") String talla,
                            @RequestParam("cantidadAdicional") int cantidadAdicional,
                            @RequestParam("tallaCalzado") String tallaCalzado) {

        ProductoModel producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        if (producto.getCategoria() == CategoriaEnum.Calzado) {
            int calzadoTallaEnum = Integer.parseInt(tallaCalzado);
            producto.getTallasCantidades().stream()
                .filter(pt -> pt.getTallaCalzado() == calzadoTallaEnum)
                .findFirst()
                .ifPresent(pt -> pt.setCantidad(pt.getCantidad() + cantidadAdicional));
            productoRepository.save(producto);
            return "redirect:/reponer";
        } else{
            TallaEnum tallaEnum = TallaEnum.valueOf(talla);
            producto.getTallasCantidades().stream()
                .filter(pt -> pt.getTalla().equals(tallaEnum))
                .findFirst()
                .ifPresent(pt -> pt.setCantidad(pt.getCantidad() + cantidadAdicional));
        productoRepository.save(producto);
        return "redirect:/reponer";
        }
    }

    @PostMapping("/imprimir")
    public String imprimir(@RequestParam("id") Long id,
                            @RequestParam("talla") String talla,
                            @RequestParam("cantidadAdicional") int cantidadAdicional,
                            @RequestParam("tallaCalzado") String tallaCalzado){
                                System.out.println("Imprimiendo orden de reposición para el producto ID: " + id +
                                ", Talla: " + talla + ", Cantidad adicional: " + cantidadAdicional +
                                ", Talla Calzado: " + tallaCalzado);
                                return "redirect:/reponer";
                            }

    // ------------------- CONVERTIR A DTO -------------------
    private ProductoFormDTO convertirADTO(ProductoModel producto) {
        ProductoFormDTO dto = new ProductoFormDTO();
        dto.setCodigo(producto.getCodigo());
        dto.setNombre(producto.getNombre());
        dto.setPrecio(producto.getPrecio());
        dto.setCategoria(producto.getCategoria().toString());
        dto.setImagenUrl(producto.getImagenUrl());

        Map<String, Integer> tallasCantidades = new HashMap<>();
        // Si el producto es Calzado, en el DTO almacenamos las claves como
        // los nombres de CalzadoTallaEnum (p.ej. "Talla_28") para que coincidan
        // con lo que el formulario espera al editar (y con la lógica de agregar/editar).
        if (producto.getCategoria() == CategoriaEnum.Calzado) {
            for (ProductoTallaModel pt : producto.getTallasCantidades()) {
                // Buscar la constante de CalzadoTallaEnum que tenga el valor entero
                int tallaInt = pt.getTallaCalzado();
                for (CalzadoTallaEnum c : CalzadoTallaEnum.values()) {
                    if (c.getTalla() == tallaInt) {
                        tallasCantidades.put(c.name(), pt.getCantidad());
                        break;
                    }
                }
            }
        } else {
            for (ProductoTallaModel pt : producto.getTallasCantidades()) {
                tallasCantidades.put(pt.getTalla().toString(), pt.getCantidad());
            }
        }
        dto.setTallasCantidades(tallasCantidades);

        return dto;
    }
}
