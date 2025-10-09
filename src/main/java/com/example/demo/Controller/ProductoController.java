package com.example.demo.Controller;

import com.example.demo.DTO.ProductoFormDTO;
import com.example.demo.Model.CategoriaEnum;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.ProductoTallaModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Repository.ProductoRepository;
import com.example.demo.Service.FileStorageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private FileStorageService fileStorageService;

    // ------------------- FORMULARIO Y LISTADO -------------------
    @GetMapping("/formularioRopa")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String mostrarFormularioYListado(@RequestParam(required = false) Long codigo, Model model) {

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

    // ------------------- AGREGAR PRODUCTO -------------------
    @PostMapping("/agregar")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String agregarProducto(@ModelAttribute ProductoFormDTO productoForm,
                                  @RequestParam("imagen") MultipartFile file) {
        try {
            ProductoModel producto = new ProductoModel();
            producto.setNombre(productoForm.getNombre());
            producto.setPrecio(productoForm.getPrecio());
            producto.setCategoria(CategoriaEnum.valueOf(productoForm.getCategoria()));

            if (!file.isEmpty()) {
                String imagenUrl = fileStorageService.saveFile(file);
                producto.setImagenUrl(imagenUrl);
            }

            producto.setTallasCantidades(new HashSet<>());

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
            return "redirect:/formularioRopa?error=Error+al+guardar+el+producto";
        }
    }

    // ------------------- EDITAR PRODUCTO -------------------
    @PostMapping("/editar")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String editarRopa(@ModelAttribute ProductoFormDTO productoForm,
                             @RequestParam(value = "imagen", required = false) MultipartFile file) {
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

            producto.getTallasCantidades().clear();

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

    // ------------------- ELIMINAR PRODUCTO -------------------
    @PostMapping("/eliminar/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String eliminarProducto(@PathVariable Long id) {
        productoRepository.deleteById(id);
        return "redirect:/formularioRopa";
    }

    // ------------------- REPONER STOCK -------------------
    @GetMapping("/reponer")
    @PreAuthorize("hasRole('Administrador') or hasRole('Asesor')")
    public String mostrarProductosBajos(Model model) {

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
    @PreAuthorize("hasRole('ADMIN') or hasRole('ASESOR')")
    public String reponerStock(@RequestParam("id") Long id,
                               @RequestParam("talla") String talla,
                               @RequestParam("cantidadAdicional") int cantidadAdicional) {

        ProductoModel producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        TallaEnum tallaEnum = TallaEnum.valueOf(talla);

        producto.getTallasCantidades().stream()
                .filter(pt -> pt.getTalla().equals(tallaEnum))
                .findFirst()
                .ifPresent(pt -> pt.setCantidad(pt.getCantidad() + cantidadAdicional));

        productoRepository.save(producto);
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
        for (ProductoTallaModel pt : producto.getTallasCantidades()) {
            tallasCantidades.put(pt.getTalla().toString(), pt.getCantidad());
        }
        dto.setTallasCantidades(tallasCantidades);

        return dto;
    }
}
