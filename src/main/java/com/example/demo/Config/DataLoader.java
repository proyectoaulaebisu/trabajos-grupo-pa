package com.example.demo.Config;

import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.Model.CarritoModel;
import com.example.demo.Model.CategoriaEnum;
import com.example.demo.Model.ClientesModel;
import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.TallaEnum;
import com.example.demo.Model.UsuarioModel;
import com.example.demo.Repository.CarritoProductoRepository;
import com.example.demo.Repository.CarritoRepository;
import com.example.demo.Repository.ClientesRepository;
import com.example.demo.Repository.ProductoRepository;
import com.example.demo.Repository.UsuarioRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Random;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner seedDB(
            ProductoRepository productoRepo,
            ClientesRepository clienteRepo,
            CarritoRepository carritoRepo,
            CarritoProductoRepository carritoProductoRepo,
            UsuarioRepository usuarioRepo,
            PasswordEncoder passwordEncoder) {

        return args -> {
            Faker faker = new Faker(new Locale("es", "ES"));
            Random random = new Random();

            // 🔹 Generar CLIENTES
            for (int i = 1; i <= 10; i++) {
                ClientesModel cliente = new ClientesModel();
                cliente.setId(i);
                cliente.setNombre(faker.name().fullName());
                cliente.setFecha_nac(Date.valueOf(
                        LocalDate.of(1970 + random.nextInt(30),
                                1 + random.nextInt(12),
                                1 + random.nextInt(28))));
                cliente.setTelefono(faker.phoneNumber().phoneNumber());
                cliente.setEmail(faker.internet().emailAddress());
                cliente.setDireccion(faker.address().fullAddress());
                cliente.setRol("Cliente");

                String clave = "Cliente" + i;
                cliente.setContrasena(clave);
                cliente.setContrasena_enc(passwordEncoder.encode(clave));
                cliente.setSaldo(30000 + (3000000 - 30000) * random.nextDouble());

                // Crear carrito vacío para el cliente
                CarritoModel carrito = new CarritoModel();
                carrito.setCostoCarrito(0.0f);
                carritoRepo.save(carrito);

                clienteRepo.save(cliente);
            }

            // 🔹 Generar USUARIOS ADMINISTRADORES
            for (int i = 1; i <= 5; i++) {
                UsuarioModel admin = new UsuarioModel();
                admin.setId(100 + i);
                admin.setNombre("Administrador " + i);
                admin.setFecha_nac(Date.valueOf(
                        LocalDate.of(1980 + random.nextInt(20),
                                1 + random.nextInt(12),
                                1 + random.nextInt(28))));
                admin.setTelefono(faker.phoneNumber().phoneNumber());
                admin.setEmail("admin" + i + "@empresa.com");
                admin.setUsrTipo("Administrador");
                String password = "admin" + i;
                admin.setContrasena(password);
                admin.setContrasena_enc(passwordEncoder.encode(password));
                usuarioRepo.save(admin);
            }

            // 🔹 Generar USUARIOS ASESORES
            for (int i = 1; i <= 5; i++) {
                UsuarioModel asesor = new UsuarioModel();
                asesor.setId(200 + i);
                asesor.setNombre("Asesor " + i);
                asesor.setFecha_nac(Date.valueOf(
                        LocalDate.of(1980 + random.nextInt(20),
                                1 + random.nextInt(12),
                                1 + random.nextInt(28))));
                asesor.setTelefono(faker.phoneNumber().phoneNumber());
                asesor.setEmail("asesor" + i + "@empresa.com");
                asesor.setUsrTipo("Asesor");
                String password = "asesor" + i;
                asesor.setContrasena(password);
                asesor.setContrasena_enc(passwordEncoder.encode(password));
                usuarioRepo.save(asesor);
            }

            String[] imagenes = {
                    "https://example.com/vestido1.jpg",
                    "https://example.com/blusa1.jpg",
                    "https://example.com/falda1.jpg",
                    "https://example.com/pantalon1.jpg"
            };

            for (int i = 1; i <= 10; i++) {
                ProductoModel producto = new ProductoModel();

                // Categoría aleatoria
                CategoriaEnum categoria = CategoriaEnum.values()[random.nextInt(CategoriaEnum.values().length)];
                producto.setCategoria(categoria);

                // Nombre según categoría
                String nombreBase;
                switch (categoria) {
                    case Vestidos -> nombreBase = "Vestido " + faker.color().name();
                    case Blusas -> nombreBase = "Blusa " + faker.commerce().material();
                    case Faldas -> nombreBase = "Falda " + faker.color().name();
                    case Pantalones -> nombreBase = "Pantalón " + faker.commerce().material();
                    default -> nombreBase = faker.commerce().productName();
                }
                producto.setNombre(nombreBase);

                // Precio entre 40k y 200k
                double precio = 40000.0 + random.nextDouble() * (200000.0 - 40000.0);
                precio = Math.round(precio * 100.0) / 100.0;
                producto.setPrecio(precio);

                // Imagen aleatoria
                producto.setImagenUrl(imagenes[random.nextInt(imagenes.length)]);

                // Tallas (XS, S, M, L) y cantidades aleatorias
                TallaEnum[] tallas = TallaEnum.values();
                for (TallaEnum talla : tallas) {
                    int cantidad = 5 + random.nextInt(20); // entre 5 y 25 unidades
                    producto.agregarTallaCantidad(talla, cantidad);
                }

                productoRepo.save(producto);
            }

            System.out.println("✅ Productos generados correctamente.");

            System.out.println("✅ Datos generados correctamente: Clientes, Administradores y Asesores.");
        };
    }
}
