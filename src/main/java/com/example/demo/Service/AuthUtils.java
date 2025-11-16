package com.example.demo.Service;

import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.CarritoProductoModel;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Repository.CarritoProductoRepository;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

@Component
public class AuthUtils {

    @Autowired
    private ClientesRepository clientesRepository;

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private CarritoProductoRepository carritoProductoRepository;

    
    public static final String SESSION_CARRITO_TEMP = "carritoTemporal";
    public static final String SESSION_REDIRECT_AFTER_LOGIN = "redirectAfterLogin";

    /// -------------------------------
    //        OBTENER CLIENTE
    // -------------------------------
    public ClientesModel getCliente(Object principal) {
        if (principal == null) return null;

        String email = null;

        if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        } else if (principal instanceof OAuth2User oauthUser) {
            email = (String) oauthUser.getAttribute("email");
        }

        if (email == null) return null;

        return clientesRepository.findByEmail(email);
    }

    // -------------------------------
    //   CARRITO TEMPORAL (INVITADO)
    // -------------------------------
    public CarritoModel getCarritoTemporal(HttpSession session) {
        Object c = session.getAttribute(SESSION_CARRITO_TEMP);
        if (c instanceof CarritoModel) {
            return (CarritoModel) c;
        }

        CarritoModel carrito = new CarritoModel();
        session.setAttribute(SESSION_CARRITO_TEMP, carrito);
        return carrito;
    }

    public void setCarritoTemporal(HttpSession session, CarritoModel carrito) {
        session.setAttribute(SESSION_CARRITO_TEMP, carrito);
    }

    public void clearCarritoTemporal(HttpSession session) {
        session.removeAttribute(SESSION_CARRITO_TEMP);
    }

    // -----------------------------------------
    //   MIGRAR CARRITO TEMPORAL → CLIENTE REAL
    // -----------------------------------------
    public void migrarCarritoTemporalACliente(ClientesModel cliente, HttpSession session) {

        CarritoModel carritoTemp = getCarritoTemporal(session);
        if (carritoTemp == null || carritoTemp.getCarritoProductos() == null
                || carritoTemp.getCarritoProductos().isEmpty()) {
            return; // No hay nada que migrar
        }

        // Obtener carrito real del cliente (debe existir después del registro/login)
        CarritoModel carritoReal = cliente.getCarrito();
        if (carritoReal == null) {
            // Esto NO debería ocurrir, pero lo creamos si falta
            carritoReal = new CarritoModel();
            carritoReal.setCliente(cliente);
            carritoRepository.save(carritoReal);
            // NO hacer save del cliente para evitar StaleObjectStateException
        }

        // Mover productos del carrito temporal al real
        for (CarritoProductoModel tempItem : carritoTemp.getCarritoProductos()) {

            CarritoProductoModel nuevo = new CarritoProductoModel();
            nuevo.setProducto(tempItem.getProducto());
            nuevo.setCantidad(tempItem.getCantidad());
            nuevo.setCarrito(carritoReal);
            nuevo.setTalla(tempItem.getTalla());
            nuevo.setTallaCalzado(tempItem.getTallaCalzado());

            carritoProductoRepository.save(nuevo);
        }

        // RECARGAR el carrito desde la BD para obtener los productos recién guardados
        carritoReal = carritoRepository.findById(carritoReal.getId()).orElse(carritoReal);
        
        // Recalcular total del carrito real
        double total = 0;
        if (carritoReal.getCarritoProductos() != null && !carritoReal.getCarritoProductos().isEmpty()) {
            total = carritoReal.getCarritoProductos().stream()
                    .mapToDouble(cp -> cp.getProducto().getPrecio() * cp.getCantidad())
                    .sum();
        }
        carritoReal.setCostoCarrito((float) total);
        carritoRepository.save(carritoReal);

        // Borrar temporal
        clearCarritoTemporal(session);
    }

    // -------------------------------
    // REDIRECCIÓN POST LOGIN
    // -------------------------------
    public void saveRedirectAfterLogin(HttpSession session, String url) {
        session.setAttribute(SESSION_REDIRECT_AFTER_LOGIN, url);
    }

    public String consumeRedirectAfterLogin(HttpSession session) {
        Object url = session.getAttribute(SESSION_REDIRECT_AFTER_LOGIN);
        if (url instanceof String) {
            session.removeAttribute(SESSION_REDIRECT_AFTER_LOGIN);
            return (String) url;
        }
        return null;
    }
}
