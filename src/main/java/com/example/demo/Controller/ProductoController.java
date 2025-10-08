package com.example.demo.Controller;

import com.example.demo.DTO.ProductoFormDTO;
import com.example.demo.Model.CategoriaEnum;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.ProductoTallaModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Repository.ProductoRepository;
//import com.example.demo.Repository.ProductoTallaRepository;
import com.example.demo.Service.FileStorageService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProductoController extends SessionController {

    @Autowired
    private ProductoRepository productoRepository;

    //@Autowired
    //private ProductoTallaRepository productoTallaRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/formularioRopa")
    public String mostrarFormularioYListado(@RequestParam(required = false) Long codigo, Model model,
            HttpSession session) {

        if (!sesionAdminOAsesor(session, model)) {
            return "redirect:/login";
        }

        if (codigo != null) {
            ProductoModel producto = productoRepository.findById(codigo).orElse(new ProductoModel());
            ProductoFormDTO productoForm = convertirADTO(producto);
            model.addAttribute("producto", productoForm);
        } else {
            model.addAttribute("producto", new ProductoFormDTO());
        }

        List<ProductoModel> productos = productoRepository.findAll();
        model.addAttribute("productos", productos);
        model.addAttribute("tallas", TallaEnum.values());
        model.addAttribute("categorias", CategoriaEnum.values());
        return "formularioRopa";
    }

    @PostMapping("/agregar")
    public String agregarProducto(@ModelAttribute ProductoFormDTO productoForm, @RequestParam("imagen") MultipartFile file) {
        try {
            ProductoModel producto = new ProductoModel();
            producto.setNombre(productoForm.getNombre());
            producto.setPrecio(productoForm.getPrecio());
            producto.setCategoria(CategoriaEnum.valueOf(productoForm.getCategoria()));
            
            if (!file.isEmpty()) {
                String imagenUrl = fileStorageService.saveFile(file);
                producto.setImagenUrl(imagenUrl);
            }

            // Inicializar la colección de tallas
            producto.setTallasCantidades(new HashSet<>());

            // Agregar las tallas y cantidades antes de guardar
            for (Map.Entry<String, Integer> entry : productoForm.getTallasCantidades().entrySet()) {
                if (entry.getValue() > 0) {
                    TallaEnum talla = TallaEnum.valueOf(entry.getKey());
                    ProductoTallaModel productoTalla = new ProductoTallaModel(producto, talla, entry.getValue());
                    producto.getTallasCantidades().add(productoTalla);
                }
            }

            // Guardar el producto con todas sus tallas
            productoRepository.save(producto);
            return "redirect:/formularioRopa";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/formularioRopa?error=Error+al+guardar+el+producto";
        }
    }

    @PostMapping("/editar")
    public String editarRopa(@ModelAttribute ProductoFormDTO productoForm, @RequestParam(value = "imagen", required = false) MultipartFile file) {
        try {
            ProductoModel producto = productoRepository.findById(productoForm.getCodigo())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            producto.setNombre(productoForm.getNombre());
            producto.setPrecio(productoForm.getPrecio());
            producto.setCategoria(CategoriaEnum.valueOf(productoForm.getCategoria()));
            
            if (file != null && !file.isEmpty()) {
                String imagenUrl = fileStorageService.saveFile(file);
                producto.setImagenUrl(imagenUrl);
            }

            // Limpiar tallas existentes manteniendo la referencia a la colección
            producto.getTallasCantidades().clear();

            // Agregar las nuevas tallas y cantidades
            for (Map.Entry<String, Integer> entry : productoForm.getTallasCantidades().entrySet()) {
                if (entry.getValue() > 0) {
                    TallaEnum talla = TallaEnum.valueOf(entry.getKey());
                    ProductoTallaModel productoTalla = new ProductoTallaModel(producto, talla, entry.getValue());
                    producto.getTallasCantidades().add(productoTalla);
                }
            }

            productoRepository.save(producto);
            return "redirect:/formularioRopa";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/formularioRopa?error=Error+al+actualizar+el+producto";
        }
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id) {
        productoRepository.deleteById(id);
        return "redirect:/formularioRopa";
    }

    private ProductoFormDTO convertirADTO(ProductoModel producto) {
        ProductoFormDTO dto = new ProductoFormDTO();
        dto.setCodigo(producto.getCodigo());
        dto.setNombre(producto.getNombre());
        dto.setPrecio(producto.getPrecio());
        dto.setCategoria(producto.getCategoria().toString());
        dto.setImagenUrl(producto.getImagenUrl());

        // Convertir tallas y cantidades a Map
        Map<String, Integer> tallasCantidades = new HashMap<>();
        for (ProductoTallaModel pt : producto.getTallasCantidades()) {
            tallasCantidades.put(pt.getTalla().toString(), pt.getCantidad());
        }
        dto.setTallasCantidades(tallasCantidades);

        return dto;
    }

    @GetMapping("/reponer")
    public String mostrarProductosBajos(Model model,  HttpSession session) {
        if (!sesionAdminOAsesor(session, model)) {
            return "redirect:/login";
        }
        
        // Buscar productos con al menos una talla con cantidad menor a 5
        List<ProductoModel> productos = productoRepository.findAll();
        List<ProductoModel> productosBajos = productos.stream()
            .filter(p -> p.getTallasCantidades().stream()
                .anyMatch(pt -> pt.getCantidad() < 5))
            .collect(Collectors.toList());
            
        Queue<ProductoModel> colaProductos = new LinkedList<>(productosBajos);
        model.addAttribute("colaProductos", colaProductos);
        return "reponer";
    }

    @PostMapping("/reponer")
    public String reponerStock(
            @RequestParam("id") Long id, 
            @RequestParam("talla") String talla,
            @RequestParam("cantidadAdicional") int cantidadAdicional,
            HttpSession session, 
            Model model) {
        if (!sesionAdminOAsesor(session, model)) {
            return "redirect:/login";
        }

        ProductoModel producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        TallaEnum tallaEnum = TallaEnum.valueOf(talla);
        
        // Buscar la talla específica y actualizar su cantidad
        producto.getTallasCantidades().stream()
            .filter(pt -> pt.getTalla().equals(tallaEnum))
            .findFirst()
            .ifPresent(pt -> pt.setCantidad(pt.getCantidad() + cantidadAdicional));

        productoRepository.save(producto);
        return "redirect:/reponer";
    }
}
